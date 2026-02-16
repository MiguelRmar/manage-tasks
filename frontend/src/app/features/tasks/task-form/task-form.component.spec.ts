import { ComponentFixture, TestBed } from '@angular/core/testing';
import { TaskFormComponent } from './task-form.component';
import { TaskService } from '../services/task.service';
import { ReactiveFormsModule } from '@angular/forms';
import { of } from 'rxjs';
import { signal, WritableSignal } from '@angular/core';
import { Task } from '../../../core/models/task.model';

describe('TaskFormComponent', () => {
    let component: TaskFormComponent;
    let fixture: ComponentFixture<TaskFormComponent>;
    let taskServiceSpy: jasmine.SpyObj<TaskService>;
    let selectedTaskSignal: WritableSignal<Task | null>;

    beforeEach(async () => {
        selectedTaskSignal = signal<Task | null>(null);
        const spy = jasmine.createSpyObj('TaskService', ['createTask', 'updateTask']);
        // Mock signal properties
        Object.defineProperty(spy, 'selectedTask', { get: () => selectedTaskSignal });

        spy.createTask.and.returnValue(of({} as Task));
        spy.updateTask.and.returnValue(of({} as Task));

        await TestBed.configureTestingModule({
            imports: [TaskFormComponent, ReactiveFormsModule],
            providers: [
                { provide: TaskService, useValue: spy }
            ]
        })
            .compileComponents();

        taskServiceSpy = TestBed.inject(TaskService) as jasmine.SpyObj<TaskService>;
        fixture = TestBed.createComponent(TaskFormComponent);
        component = fixture.componentInstance;
        fixture.detectChanges();
    });

    it('should create', () => {
        expect(component).toBeTruthy();
    });

    it('should be invalid when empty', () => {
        expect(component.taskForm.valid).toBeFalsy();
    });

    it('should validate title pattern', () => {
        const titleControl = component.taskForm.controls['title']; // Access via controls property for stricter typing if needed, or get()
        // Using get() is safer
        const ctrl = component.taskForm.get('title');

        ctrl?.setValue('123');
        expect(ctrl?.hasError('pattern')).toBeTruthy();

        ctrl?.setValue('Valid Title');
        expect(ctrl?.hasError('pattern')).toBeFalsy();
    });

    it('should call createTask on submit when no selected task', () => {
        component.taskForm.setValue({ title: 'New Task', description: 'Desc' });
        component.onSubmit();
        expect(taskServiceSpy.createTask).toHaveBeenCalled();
        const args = taskServiceSpy.createTask.calls.mostRecent().args[0];
        expect(args.title).toBe('New Task');
    });

    it('should call updateTask on submit when selected task exists', () => {
        const task: Task = { id: 1, title: 'Edit Me', description: 'Desc', completed: false };
        selectedTaskSignal.set(task);
        fixture.detectChanges(); // Trigger effect

        component.taskForm.setValue({ title: 'Updated Title', description: 'Updated Desc' });
        component.onSubmit();

        expect(taskServiceSpy.updateTask).toHaveBeenCalled();
        const args = taskServiceSpy.updateTask.calls.mostRecent().args[0];
        expect(args.id).toBe(1);
        expect(args.title).toBe('Updated Title');
    });

    it('should populate form when selectedTask changes', () => {
        const task: Task = { id: 1, title: 'Edit Me', description: 'Desc', completed: false };
        selectedTaskSignal.set(task);
        fixture.detectChanges();

        expect(component.taskForm.value.title).toEqual('Edit Me');
        expect(component.taskForm.value.description).toEqual('Desc');
    });
});
