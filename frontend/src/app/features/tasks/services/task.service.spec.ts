import { TestBed } from '@angular/core/testing';
import { TaskService } from './task.service';
import { ApiService } from '../../../core/services/api.service';
import { of } from 'rxjs';
import { Task } from '../../../core/models/task.model';

describe('TaskService', () => {
    let service: TaskService;
    let apiServiceSpy: jasmine.SpyObj<ApiService>;

    const mockTasks: Task[] = [
        { id: 1, title: 'Task 1', description: 'Desc 1', completed: false, createdAt: '2023-01-01' },
        { id: 2, title: 'Task 2', description: 'Desc 2', completed: true, createdAt: '2023-01-02' }
    ];

    beforeEach(() => {
        const spy = jasmine.createSpyObj('ApiService', ['get', 'post', 'put', 'delete', 'getFullResponse']);

        TestBed.configureTestingModule({
            providers: [
                TaskService,
                { provide: ApiService, useValue: spy }
            ]
        });

        spy.getFullResponse.and.returnValue(of({ body: mockTasks, headers: { get: () => '10' } }));

        apiServiceSpy = TestBed.inject(ApiService) as jasmine.SpyObj<ApiService>;
        service = TestBed.inject(TaskService);
    });

    it('should be created and load tasks', () => {
        expect(service).toBeTruthy();
        expect(apiServiceSpy.getFullResponse).toHaveBeenCalled();
        expect(service.tasks()).toEqual(mockTasks);
    });

    it('should create a task', () => {
        const newTask: Task = { id: 3, title: 'Task 3', description: 'Desc 3', completed: false, createdAt: '2023-01-03' };
        apiServiceSpy.post.and.returnValue(of(newTask));

        // Update mock for re-fetch
        const expectedTasks = [newTask, ...mockTasks];
        apiServiceSpy.getFullResponse.and.returnValue(of({ body: expectedTasks, headers: { get: () => '11' } }));

        service.createTask(newTask).subscribe(task => {
            expect(task).toEqual(newTask);
        });

        expect(service.tasks()).toEqual(expectedTasks);
    });

    it('should update a task', () => {
        const updatedTask: Task = { ...mockTasks[0], title: 'Updated Task 1' };
        apiServiceSpy.put.and.returnValue(of(updatedTask));

        // Update mock for re-fetch
        const expectedTasks = [updatedTask, mockTasks[1]];
        apiServiceSpy.getFullResponse.and.returnValue(of({ body: expectedTasks, headers: { get: () => '10' } }));

        service.updateTask(updatedTask).subscribe(task => {
            expect(task).toEqual(updatedTask);
        });

        const tasks = service.tasks();
        expect(tasks.find(t => t.id === 1)).toEqual(updatedTask);
    });

    it('should delete a task', () => {
        apiServiceSpy.delete.and.returnValue(of(void 0));

        // Update mock for re-fetch
        const expectedTasks = [mockTasks[1]];
        apiServiceSpy.getFullResponse.and.returnValue(of({ body: expectedTasks, headers: { get: () => '9' } }));

        service.deleteTask(1).subscribe();

        const tasks = service.tasks();
        expect(tasks.length).toBe(1);
        expect(tasks.find(t => t.id === 1)).toBeUndefined();
    });

    it('should get task by id', () => {
        const task = service.getTaskById(1);
        expect(task).toEqual(mockTasks[0]);
    });
});
