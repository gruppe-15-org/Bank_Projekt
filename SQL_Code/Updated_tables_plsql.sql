-- Hinzufügen eines PL/SQL Triggers, welcher sicherstellt, dass (bei neuen Konten) kein höheres Dispolimit vergeben wird als erlaubt ist.
DELIMITER
//

CREATE TRIGGER trg_dispolimit_insert
    BEFORE INSERT
    ON tbl_konten
    FOR EACH ROW
BEGIN
    DECLARE v_maxDispolimit DECIMAL(15,2);

    SELECT maxDispolimit
    INTO v_maxDispolimit
    FROM tbl_kontoarten
    WHERE kontoartID = NEW.kontoartID;

    IF NEW.dispolimit > v_maxDispolimit THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT =
            'Dispolimit überschreitet das Maximum der Kontoart';
END IF;
END
//

DELIMITER ;

-- Hinzufügen eines PL/SQL Triggers, welcher sicherstellt, dass nachträgliche Änderungen am Konto ebenfalls mit dem Dispolimit vereinbar sind.
DELIMITER
//

CREATE TRIGGER trg_dispolimit_update
    BEFORE UPDATE
    ON tbl_konten
    FOR EACH ROW
BEGIN
    DECLARE v_maxDispolimit DECIMAL(15,2);

    SELECT maxDispolimit
    INTO v_maxDispolimit
    FROM tbl_kontoarten
    WHERE kontoartID = NEW.kontoartID;

    IF NEW.dispolimit > v_maxDispolimit THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT =
            'Dispolimit überschreitet das Maximum der Kontoart';
END IF;
END
//

DELIMITER ;

-- Hinzufügen eines PL/SQL Triggers, welcher sicherstellt, dass bei nachträglichen Änderungen von den Dispolimits kein Konto ein aktuell höher überzogenen Dispo hat.
DELIMITER
//

CREATE TRIGGER trg_maxDispolimit_update
    BEFORE UPDATE
    ON tbl_kontoarten
    FOR EACH ROW
BEGIN
    IF EXISTS (
        SELECT 1
        FROM tbl_konten
        WHERE kontoartID = OLD.kontoartID
        AND dispolimit > NEW.maxDispolimit
    ) THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT =
            'Es existieren Konten mit einem hoeheren Dispolimit';
END IF;
END
//

DELIMITER ;