ALTER SESSION SET CONTAINER = FREEPDB1;
ALTER SESSION SET CURRENT_SCHEMA = SYSMAN;

CREATE OR REPLACE PACKAGE TASK_PKG AS

    -- Get all tasks
    FUNCTION GET_ALL_TASKS RETURN SYS_REFCURSOR;
    
    -- Get task by ID
    FUNCTION GET_TASK_BY_ID(p_task_id IN NUMBER) RETURN SYS_REFCURSOR;
    
    -- Get tasks with filtering and pagination
    FUNCTION GET_TASKS_FILTERED(
        p_title IN VARCHAR2, 
        p_completed IN NUMBER, 
        p_offset IN NUMBER, 
        p_limit IN NUMBER
    ) RETURN SYS_REFCURSOR;

    -- Count tasks with filtering
    FUNCTION COUNT_TASKS_FILTERED(
        p_title IN VARCHAR2, 
        p_completed IN NUMBER
    ) RETURN NUMBER;
    
    -- Create a new task
    PROCEDURE CREATE_TASK(
        p_title IN VARCHAR2,
        p_description IN VARCHAR2,
        p_task_id OUT NUMBER
    );
    
    -- Update an existing task
    PROCEDURE UPDATE_TASK(
        p_task_id IN NUMBER,
        p_title IN VARCHAR2,
        p_description IN VARCHAR2,
        p_completed IN NUMBER
    );
    
    -- Delete a task
    PROCEDURE DELETE_TASK(p_task_id IN NUMBER);

END TASK_PKG;
/
