-- Oracle. Ejecutar como propietario de las tablas si se conserva el esquema anterior.
-- Respaldar los datos antes de detener una instancia que use create-drop.
DECLARE
    cantidad NUMBER;
BEGIN
    SELECT COUNT(*) INTO cantidad
    FROM user_tables WHERE table_name = 'USUARIOS_OAUTH';
    IF cantidad = 0 THEN
        RETURN;
    END IF;

    SELECT COUNT(*) INTO cantidad
    FROM user_tab_columns
    WHERE table_name = 'USUARIOS_OAUTH' AND column_name = 'ESTADO_REGISTRO';
    IF cantidad = 0 THEN
        EXECUTE IMMEDIATE 'ALTER TABLE USUARIOS_OAUTH ADD
            (ESTADO_REGISTRO VARCHAR2(10) DEFAULT ''ACTIVO'' NOT NULL)';
    END IF;

    EXECUTE IMMEDIATE 'SELECT COUNT(*) FROM (
        SELECT UPPER(TRIM(USERNAME)) FROM USUARIOS_OAUTH
        WHERE ESTADO_REGISTRO = ''ACTIVO''
        GROUP BY UPPER(TRIM(USERNAME)) HAVING COUNT(*) > 1
    )' INTO cantidad;
    IF cantidad > 0 THEN
        RAISE_APPLICATION_ERROR(-20001, 'Hay usuarios activos duplicados al ignorar mayúsculas y espacios.');
    END IF;

    -- Solo la restricción de unicidad de USERNAME generada por el modelo anterior.
    FOR restriccion IN (
        SELECT c.constraint_name
        FROM user_constraints c
        JOIN user_cons_columns col ON col.constraint_name = c.constraint_name
                                  AND col.table_name = c.table_name
        WHERE c.table_name = 'USUARIOS_OAUTH' AND c.constraint_type = 'U'
        GROUP BY c.constraint_name
        HAVING COUNT(*) = 1 AND MAX(col.column_name) = 'USERNAME'
    ) LOOP
        EXECUTE IMMEDIATE 'ALTER TABLE USUARIOS_OAUTH DROP CONSTRAINT ' ||
            DBMS_ASSERT.ENQUOTE_NAME(restriccion.constraint_name, FALSE);
    END LOOP;
END;
/
