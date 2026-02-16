import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../../core/services/auth.service';
import { NotificationService } from '../../../core/services/notification.service';
import { TaskService } from '../services/task.service';
import { ThemeService } from '../../../core/services/theme.service';
import { KanbanBoardComponent } from '../kanban-board/kanban-board.component';
import { TaskFormComponent } from '../task-form/task-form.component';

@Component({
  selector: 'app-task-list',
  standalone: true,
  imports: [CommonModule, FormsModule, TaskFormComponent, KanbanBoardComponent],
  templateUrl: './task-list.component.html',
  styleUrl: './task-list.component.scss'
})
export class TaskListComponent implements OnInit {
  taskService = inject(TaskService);
  authService = inject(AuthService);
  notificationService = inject(NotificationService);
  themeService = inject(ThemeService);

  searchTerm: string = '';
  viewMode: 'list' | 'board' = 'list';

  ngOnInit() {
    this.taskService.loadTasks();
  }

  onSearch() {
    this.taskService.setSearch(this.searchTerm);
  }

  toggleTheme() {
    this.themeService.toggleTheme();
  }

  onFilterChange(status: boolean | null) {
    this.taskService.setStatusFilter(status);
  }

  nextPage() {
    const totalPages = Math.ceil(this.taskService.totalTasks() / this.taskService.pageSize());
    if (this.taskService.currentPage() < totalPages - 1) {
      this.taskService.setPage(this.taskService.currentPage() + 1);
    }
  }

  prevPage() {
    if (this.taskService.currentPage() > 0) {
      this.taskService.setPage(this.taskService.currentPage() - 1);
    }
  }

  toggleTask(task: any) {
    const updatedTask = { ...task, completed: !task.completed };
    this.taskService.updateTask(updatedTask).subscribe({
      next: () => this.notificationService.show('Tarea actualizada'),
      error: () => this.notificationService.show('Error al actualizar tarea', 'error')
    });
  }

  onDelete(id: number) {
    if (confirm('¿Estás seguro de eliminar esta tarea?')) {
      this.taskService.deleteTask(id).subscribe({
        next: () => this.notificationService.show('Tarea eliminada'),
        error: () => this.notificationService.show('Error al eliminar tarea', 'error')
      });
    }
  }

  onEdit(task: any) {
    this.taskService.selectedTask.set(task);
  }

  get totalPages(): number {
    return Math.ceil(this.taskService.totalTasks() / this.taskService.pageSize());
  }
}
