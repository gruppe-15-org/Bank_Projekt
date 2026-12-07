package org.example;

import com.jcraft.jsch.JSch;
import com.jcraft.jsch.JSchException;
import com.jcraft.jsch.Session;
import io.github.cdimascio.dotenv.Dotenv;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Stellt die Verbindung zur MariaDB her.
 * <p>
 * Ist in der .env ein SSH_HOST gesetzt, wird die Datenbank über einen SSH-Tunnel erreicht
 * (so wie im DbVisualizer). Ohne SSH_HOST wird wie bisher direkt DB_URL benutzt.
 * <p>
 * Alle Zugangsdaten stehen in der .env (siehe .env.example), nicht im Code.
 */
public class DatenbankConnection {

    private static Session sshSession;   // offener SSH-Tunnel (null = noch keiner offen)
    private static String tunnelUrl;     // JDBC-URL, die durch den Tunnel zeigt

    private DatenbankConnection() {
    }

    /**
     * Gibt eine neue Datenbankverbindung zurück. Der Tunnel wird beim ersten Aufruf geöffnet
     * und für alle weiteren Aufrufe wiederverwendet.
     */
    public static synchronized Connection getConnection() throws SQLException {
        Dotenv env = Dotenv.configure().ignoreIfMissing().load();

        String user = env.get("DB_USER");
        String password = env.get("DB_PASSWORD", "");

        String url;
        if (isSet(env.get("SSH_HOST"))) {
            url = oeffneTunnel(env);
        } else {
            url = env.get("DB_URL");
            if (!isSet(url)) {
                throw new SQLException("Weder SSH_HOST noch DB_URL sind in der .env gesetzt. "
                        + "Bitte .env.example nach .env kopieren und ausfüllen.");
            }
        }
        return DriverManager.getConnection(url, user, password);
    }

    /**
     * Schließt den SSH-Tunnel (falls einer offen ist). Wird beim Beenden der JVM auch automatisch aufgerufen.
     */
    public static synchronized void close() {
        if (sshSession != null) {
            sshSession.disconnect();
            sshSession = null;
            tunnelUrl = null;
        }
    }

    private static String oeffneTunnel(Dotenv env) throws SQLException {
        if (sshSession != null && sshSession.isConnected() && tunnelUrl != null) {
            return tunnelUrl;
        }
        close(); // einen eventuell abgestürzten Tunnel aufräumen

        String sshHost = env.get("SSH_HOST");
        int sshPort = Integer.parseInt(env.get("SSH_PORT", "22"));
        String sshUser = env.get("SSH_USER");
        String sshPassword = env.get("SSH_PASSWORD", "");

        // Ziel aus Sicht des SSH-Servers (der Pi): die Datenbank läuft dort auf localhost
        String dbHost = env.get("DB_HOST", "127.0.0.1");
        int dbPort = Integer.parseInt(env.get("DB_PORT", "3306"));
        String dbName = env.get("DB_NAME", "bankprojekt");
        // SSL-Modus: Zertifikat des Pi ist selbstsigniert; die Strecke ist durch SSH schon verschlüsselt
        String sslMode = env.get("DB_SSL_MODE", "trust");

        try {
            JSch jsch = new JSch();
            String knownHosts = env.get("SSH_KNOWN_HOSTS");
            Session session = jsch.getSession(sshUser, sshHost, sshPort);
            session.setPassword(sshPassword);
            if (isSet(knownHosts)) {
                // Sicher: nur bekannte Server-Schlüssel akzeptieren
                jsch.setKnownHosts(knownHosts);
                session.setConfig("StrictHostKeyChecking", "yes");
            } else {
                // Bequem für das Schulnetz: Server-Schlüssel wird nicht geprüft
                session.setConfig("StrictHostKeyChecking", "no");
            }
            session.setDaemonThread(true); // der Tunnel hält die JVM nicht am Leben
            session.connect(10_000);

            // lokaler Port 0 = Betriebssystem sucht einen freien Port aus (kein Konflikt mit z. B. 3307)
            int localPort = session.setPortForwardingL(0, dbHost, dbPort);

            sshSession = session;
            tunnelUrl = "jdbc:mariadb://127.0.0.1:" + localPort + "/" + dbName + "?sslMode=" + sslMode;
            Runtime.getRuntime().addShutdownHook(new Thread(DatenbankConnection::close));
            return tunnelUrl;
        } catch (JSchException e) {
            close();
            throw new SQLException("SSH-Tunnel zu " + sshHost + ":" + sshPort + " fehlgeschlagen: " + e.getMessage(), e);
        }
    }

    private static boolean isSet(String value) {
        return value != null && !value.isBlank();
    }

    /**
     * Kleiner Verbindungstest: Aufruf über die IDE oder mit "mvn exec:java -Dexec.mainClass=org.example.DatenbankConnection".
     */
    static void main() {
        try (Connection conn = getConnection()) {
            if (conn != null && !conn.isClosed()) {
                System.out.println("Verbindung zur MariaDB auf dem Pi erfolgreich!");
            }
        } catch (SQLException e) {
            System.err.println("Verbindungsfehler: " + e.getMessage());
            e.printStackTrace();
        } finally {
            close();
        }
    }
}
