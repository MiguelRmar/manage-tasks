import { Component, inject, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { CdkDragDrop, DragDropModule, moveItemInArray, transferArrayItem } from '@angular/cdk/drag-drop';
import { TaskService } from '../services/task.service';
import { Task } from '../../../core/models/task.model';
import { NotificationService } from '../../../core/services/notification.service';

@Component({
  selector: 'app-kanban-board',
  standalone: true,
  imports: [CommonModule, DragDropModule],
  templateUrl: './kanban-board.component.html',
  styleUrl: './kanban-board.component.scss'
})
export class KanbanBoardComponent {
  taskService = inject(TaskService);
  notificationService = inject(NotificationService);

  pendingTasks = computed(() => this.taskService.tasks().filter(t => !t.completed));
  completedTasks = computed(() => this.taskService.tasks().filter(t => t.completed));

  drop(event: CdkDragDrop<Task[]>) {
    if (event.previousContainer === event.container) {
      moveItemInArray(event.container.data, event.previousIndex, event.currentIndex);
    } else {
      const task = event.previousContainer.data[event.previousIndex];
      const isCompleted = event.container.id === 'completedList';

      const updatedTask = { ...task, completed: isCompleted };

      this.taskService.updateTask(updatedTask).subscribe({
        next: () => {
          this.notificationService.show(`Tarea movida a ${updatedTask.completed ? 'Completadas' : 'Pendientes'}`);
        },
        error: () => this.notificationService.show('Error al mover tarea', 'error')
      });
    }
  }
}
