ALTER SESSION SET CONTAINER = FREEPDB1;
ALTER SESSION SET CURRENT_SCHEMA = SYSMAN;

CREATE OR REPLACE PACKAGE BODY TASK_PKG AS

    -- Get all tasks
    FUNCTION GET_ALL_TASKS RETURN SYS_REFCURSOR IS
        v_cursor SYS_REFCURSOR;
    BEGIN
        OPEN v_cursor FOR
            SELECT * FROM TASKS ORDER BY CREATED_AT DESC;
        RETURN v_cursor;
    END GET_ALL_TASKS;
    
    -- Get task by ID
    FUNCTION GET_TASK_BY_ID(p_task_id IN NUMBER) RETURN SYS_REFCURSOR IS
        v_cursor SYS_REFCURSOR;
    BEGIN
        OPEN v_cursor FOR
            SELECT * FROM TASKS WHERE TASK_ID = p_task_id;
        RETURN v_cursor;
    END GET_TASK_BY_ID;

    -- Get tasks with filtering and pagination
    FUNCTION GET_TASKS_FILTERED(
        p_title IN VARCHAR2, 
        p_completed IN NUMBER, 
        p_offset IN NUMBER, 
        p_limit IN NUMBER
    ) RETURN SYS_REFCURSOR IS
        v_cursor SYS_REFCURSOR;
    BEGIN
        OPEN v_cursor FOR
            SELECT * FROM TASKS 
            WHERE (p_title IS NULL OR LOWER(TITLE) LIKE LOWER('%' || p_title || '%'))
            AND (p_completed IS NULL OR COMPLETED = p_completed)
            ORDER BY CREATED_AT DESC
            OFFSET p_offset ROWS FETCH NEXT p_limit ROWS ONLY;
        RETURN v_cursor;
    END GET_TASKS_FILTERED;

    -- Count tasks with filtering
    FUNCTION COUNT_TASKS_FILTERED(
        p_title IN VARCHAR2, 
        p_completed IN NUMBER
    ) RETURN NUMBER IS
        v_count NUMBER;
    BEGIN
        SELECT COUNT(*) INTO v_count FROM TASKS
        WHERE (p_title IS NULL OR LOWER(TITLE) LIKE LOWER('%' || p_title || '%'))
        AND (p_completed IS NULL OR COMPLETED = p_completed);
        return v_count;
    END COUNT_TASKS_FILTERED;
    
    -- Create a new task
    PROCEDURE CREATE_TASK(
        p_title IN VARCHAR2,
        p_description IN VARCHAR2,
        p_task_id OUT NUMBER
    ) IS
    BEGIN
        INSERT INTO TASKS (TITLE, DESCRIPTION)
        VALUES (p_title, p_description)
        RETURNING TASK_ID INTO p_task_id;
        
        COMMIT;
    EXCEPTION
        WHEN OTHERS THEN
            ROLLBACK;
            RAISE;
    END CREATE_TASK;
    
    -- Update an existing task
    PROCEDURE UPDATE_TASK(
        p_task_id IN NUMBER,
        p_title IN VARCHAR2,
        p_description IN VARCHAR2,
        p_completed IN NUMBER
    ) IS
    BEGIN
        UPDATE TASKS
        SET TITLE = p_title,
            DESCRIPTION = p_description,
            COMPLETED = p_completed,
            UPDATED_AT = SYSDATE
        WHERE TASK_ID = p_task_id;
        
        IF SQL%ROWCOUNT = 0 THEN
            RAISE_APPLICATION_ERROR(-20001, 'Task not found');
        END IF;
        
        COMMIT;
    EXCEPTION
        WHEN OTHERS THEN
            ROLLBACK;
            RAISE;
    END UPDATE_TASK;
    
    -- Delete a task
    PROCEDURE DELETE_TASK(p_task_id IN NUMBER) IS
    BEGIN
        DELETE FROM TASKS WHERE TASK_ID = p_task_id;
        
        IF SQL%ROWCOUNT = 0 THEN
             RAISE_APPLICATION_ERROR(-20001, 'Task not found');
        END IF;
        
        COMMIT;
    EXCEPTION
        WHEN OTHERS THEN
            ROLLBACK;
            RAISE;
    END DELETE_TASK;

END TASK_PKG;
/
