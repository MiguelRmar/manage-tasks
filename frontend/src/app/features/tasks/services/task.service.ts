import { Injectable, computed, inject, signal } from '@angular/core';
import { ApiService } from '../../../core/services/api.service';
import { Task } from '../../../core/models/task.model';
import { tap, catchError, throwError } from 'rxjs';
import { HttpParams } from '@angular/common/http';

@Injectable({
    providedIn: 'root'
})
export class TaskService {
    private api = inject(ApiService);

    // State
    private tasksSignal = signal<Task[]>([]);
    totalTasks = signal<number>(0);
    currentPage = signal<number>(0);
    pageSize = signal<number>(10);
    searchQuery = signal<string>('');
    statusFilter = signal<boolean | null>(null); // null = all, true = completed, false = pending

    selectedTask = signal<Task | null>(null);
    isLoading = signal<boolean>(false);

    // Selectors
    readonly tasks = computed(() => this.tasksSignal());

    constructor() {
        this.loadTasks();
    }

    loadTasks() {
        this.isLoading.set(true);
        let params = new HttpParams()
            .set('page', this.currentPage().toString())
            .set('size', this.pageSize().toString());

        if (this.searchQuery()) {
            params = params.set('title', this.searchQuery());
        }

        const status = this.statusFilter();
        if (status !== null) {
            params = params.set('completed', status.toString());
        }

        this.api.getFullResponse<Task[]>('tasks', params)
            .pipe(catchError(error => this.handleError(error)))
            .subscribe(response => {
                this.tasksSignal.set(response.body || []);
                const total = response.headers.get('X-Total-Count');
                if (total) {
                    this.totalTasks.set(parseInt(total, 10));
                }
                this.isLoading.set(false);
            });
    }

    setPage(page: number) {
        this.currentPage.set(page);
        this.loadTasks();
    }

    setSearch(query: string) {
        this.searchQuery.set(query);
        this.currentPage.set(0);
        this.loadTasks();
    }

    setStatusFilter(status: boolean | null) {
        this.statusFilter.set(status);
        this.currentPage.set(0);
        this.loadTasks();
    }

    getAllTasks() {
        this.loadTasks();
    }

    getTaskById(id: number) {
        return this.tasksSignal().find(t => t.id === id);
    }

    createTask(task: Task) {
        return this.api.post<Task>('tasks', task).pipe(
            tap(() => this.loadTasks()),
            catchError(error => this.handleError(error))
        );
    }

    updateTask(task: Task) {
        return this.api.put<Task>(`tasks/${task.id}`, task).pipe(
            tap(() => this.loadTasks()),
            catchError(error => this.handleError(error))
        );
    }

    deleteTask(id: number) {
        return this.api.delete(`tasks/${id}`).pipe(
            tap(() => this.loadTasks()),
            catchError(error => this.handleError(error))
        );
    }

    private handleError(error: any) {
        console.error('An error occurred:', error);
        this.isLoading.set(false);
        return throwError(() => new Error('Something bad happened; please try again later.'));
    }
}
