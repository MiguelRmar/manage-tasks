import { ComponentFixture, TestBed, fakeAsync, tick } from '@angular/core/testing';
import { TaskListComponent } from './task-list.component';
import { TaskService } from '../services/task.service';
import { of } from 'rxjs';
import { signal, WritableSignal } from '@angular/core';
import { Task } from '../../../core/models/task.model';
import { AuthService } from '../../../core/services/auth.service';
import { NotificationService } from '../../../core/services/notification.service';
import { ThemeService } from '../../../core/services/theme.service';
import { ActivatedRoute } from '@angular/router';

import { Component, Input, Output, EventEmitter } from '@angular/core';
import { TaskFormComponent } from '../task-form/task-form.component';
import { KanbanBoardComponent } from '../kanban-board/kanban-board.component';

@Component({
    selector: 'app-task-form',
    standalone: true,
    template: ''
})
class MockTaskFormComponent {
    @Input() task: Task | null = null;
    @Output() save = new EventEmitter<Task>();
    @Output() cancel = new EventEmitter<void>();
}

@Component({
    selector: 'app-kanban-board',
    standalone: true,
    template: ''
})
class MockKanbanBoardComponent {
    @Input() tasks: Task[] = [];
    @Output() updateTask = new EventEmitter<Task>();
}

describe('TaskListComponent', () => {
    let component: TaskListComponent;
    let fixture: ComponentFixture<TaskListComponent>;
    let taskServiceSpy: jasmine.SpyObj<TaskService>;
    let notificationServiceSpy: jasmine.SpyObj<NotificationService>;
    let themeServiceSpy: jasmine.SpyObj<ThemeService>;

    // Signals
    let tasksSignal: WritableSignal<Task[]>;
    let selectedTaskSignal: WritableSignal<Task | null>;
    let totalTasksSignal: WritableSignal<number>;
    let pageSizeSignal: WritableSignal<number>;
    let currentPageSignal: WritableSignal<number>;
    let statusFilterSignal: WritableSignal<boolean | null>;
    let isLoadingSignal: WritableSignal<boolean>;
    let darkModeSignal: WritableSignal<boolean>;

    beforeEach(async () => {
        tasksSignal = signal<Task[]>([]);
        selectedTaskSignal = signal<Task | null>(null);
        totalTasksSignal = signal<number>(0);
        pageSizeSignal = signal<number>(10);
        currentPageSignal = signal<number>(0);
        statusFilterSignal = signal<boolean | null>(null);
        isLoadingSignal = signal<boolean>(false);
        darkModeSignal = signal<boolean>(false);

        const taskSpy = jasmine.createSpyObj('TaskService', [
            'loadTasks', 'setSearch', 'setStatusFilter', 'setPage', 'updateTask', 'deleteTask'
        ]);
        Object.defineProperty(taskSpy, 'tasks', { get: () => tasksSignal });
        Object.defineProperty(taskSpy, 'selectedTask', { get: () => selectedTaskSignal });
        Object.defineProperty(taskSpy, 'totalTasks', { get: () => totalTasksSignal });
        Object.defineProperty(taskSpy, 'pageSize', { get: () => pageSizeSignal });
        Object.defineProperty(taskSpy, 'currentPage', { get: () => currentPageSignal });
        Object.defineProperty(taskSpy, 'statusFilter', { get: () => statusFilterSignal });
        Object.defineProperty(taskSpy, 'isLoading', { get: () => isLoadingSignal });

        taskSpy.updateTask.and.returnValue(of({} as Task));
        taskSpy.deleteTask.and.returnValue(of(void 0));
        taskSpy.loadTasks.and.returnValue(Promise.resolve());

        const authSpy = jasmine.createSpyObj('AuthService', ['logout']);

        const notifSpy = jasmine.createSpyObj('NotificationService', ['show']);

        const themeSpy = jasmine.createSpyObj('ThemeService', ['toggleTheme']);
        Object.defineProperty(themeSpy, 'darkMode', { get: () => darkModeSignal });

        await TestBed.configureTestingModule({
            imports: [TaskListComponent],
            providers: [
                { provide: TaskService, useValue: taskSpy },
                { provide: AuthService, useValue: authSpy },
                { provide: NotificationService, useValue: notifSpy },
                { provide: ThemeService, useValue: themeSpy },
                { provide: ActivatedRoute, useValue: {} }
            ]
        })
            .overrideComponent(TaskListComponent, {
                remove: { imports: [TaskFormComponent, KanbanBoardComponent] },
                add: { imports: [MockTaskFormComponent, MockKanbanBoardComponent] }
            })
            .compileComponents();

        taskServiceSpy = TestBed.inject(TaskService) as jasmine.SpyObj<TaskService>;
        notificationServiceSpy = TestBed.inject(NotificationService) as jasmine.SpyObj<NotificationService>;
        themeServiceSpy = TestBed.inject(ThemeService) as jasmine.SpyObj<ThemeService>;

        fixture = TestBed.createComponent(TaskListComponent);
        component = fixture.componentInstance;
        fixture.detectChanges();
    });

    it('should create', () => {
        expect(component).toBeTruthy();
    });

    it('should load tasks on init', () => {
        expect(taskServiceSpy.loadTasks).toHaveBeenCalled();
    });

    it('should call updateTask on toggle', () => {
        const task = { id: 1, completed: false } as Task;
        component.toggleTask(task);

        expect(taskServiceSpy.updateTask).toHaveBeenCalled();
        const args = taskServiceSpy.updateTask.calls.mostRecent().args[0];
        expect(args.id).toBe(1);
        expect(args.completed).toBe(true);
        expect(notificationServiceSpy.show).toHaveBeenCalledWith('Tarea actualizada');
    });

    it('should call deleteTask on delete confirmation', () => {
        spyOn(window, 'confirm').and.returnValue(true);
        component.onDelete(1);
        expect(taskServiceSpy.deleteTask).toHaveBeenCalledWith(1);
        expect(notificationServiceSpy.show).toHaveBeenCalledWith('Tarea eliminada');
    });

    it('should NOT call deleteTask if delete is cancelled', () => {
        spyOn(window, 'confirm').and.returnValue(false);
        component.onDelete(1);
        expect(taskServiceSpy.deleteTask).not.toHaveBeenCalled();
    });

    it('should set selectedTask on edit', () => {
        const task = { id: 1 } as Task;
        component.onEdit(task);
        expect(selectedTaskSignal()).toEqual(task);
    });

    it('should search tasks', () => {
        component.searchTerm = 'test';
        component.onSearch();
        expect(taskServiceSpy.setSearch).toHaveBeenCalledWith('test');
    });

    it('should filter tasks', () => {
        component.onFilterChange(true);
        expect(taskServiceSpy.setStatusFilter).toHaveBeenCalledWith(true);
    });

    it('should toggle theme', () => {
        component.toggleTheme();
        expect(themeServiceSpy.toggleTheme).toHaveBeenCalled();
    });

    it('should calculate pagination correctly', () => {
        totalTasksSignal.set(25);
        pageSizeSignal.set(10);
        currentPageSignal.set(0);

        expect(component.totalPages).toBe(3);

        component.nextPage();
        expect(taskServiceSpy.setPage).toHaveBeenCalledWith(1);

        currentPageSignal.set(1);
        component.nextPage();
        expect(taskServiceSpy.setPage).toHaveBeenCalledWith(2);

        currentPageSignal.set(2);
        component.nextPage(); // Should not advance
        expect(taskServiceSpy.setPage).toHaveBeenCalledTimes(2);

        component.prevPage();
        expect(taskServiceSpy.setPage).toHaveBeenCalledWith(1);
    });
});
