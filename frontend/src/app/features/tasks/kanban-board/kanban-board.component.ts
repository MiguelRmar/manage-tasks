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
    template: `
    <div class="kanban-board">
      <div class="column pending">
        <h3>Pendientes</h3>
        <div
          cdkDropList
          id="pendingList"
          #pendingList="cdkDropList"
          [cdkDropListData]="pendingTasks()"
          [cdkDropListConnectedTo]="[completedList]"
          class="task-list"
          (cdkDropListDropped)="drop($event)">
          @for (task of pendingTasks(); track task.id) {
            <div class="task-card" cdkDrag>
              <div class="task-content">
                <h4>{{ task.title }}</h4>
                <p>{{ task.description }}</p>
              </div>
            </div>
          }
        </div>
      </div>

      <div class="column completed">
        <h3>Completadas</h3>
        <div
          cdkDropList
          id="completedList"
          #completedList="cdkDropList"
          [cdkDropListData]="completedTasks()"
          [cdkDropListConnectedTo]="[pendingList]"
          class="task-list"
          (cdkDropListDropped)="drop($event)">
          @for (task of completedTasks(); track task.id) {
            <div class="task-card" cdkDrag>
              <div class="task-content">
                <h4>{{ task.title }}</h4>
                <p>{{ task.description }}</p>
              </div>
            </div>
          }
        </div>
      </div>
    </div>
  `,
    styles: [`
    .kanban-board {
      display: flex;
      gap: 2rem;
      padding: 1rem;
      height: calc(100vh - 200px);
    }

    .column {
      flex: 1;
      background: var(--bg-color);
      border-radius: 8px;
      padding: 1rem;
      border: 1px solid var(--border-color);
      display: flex;
      flex-direction: column;

      h3 {
        margin-top: 0;
        margin-bottom: 1rem;
        color: var(--text-color);
      }
    }

    .task-list {
      flex: 1;
      min-height: 100px;
      display: flex;
      flex-direction: column;
      gap: 1rem;
    }

    .task-card {
      padding: 1rem;
      background: var(--card-bg);
      border-radius: 6px;
      box-shadow: 0 2px 4px var(--shadow-color);
      cursor: move;
      color: var(--text-color);
      border: 1px solid var(--border-color);
      transition: transform 0.2s, box-shadow 0.2s;

      &:hover {
        transform: translateY(-2px);
        box-shadow: 0 4px 8px var(--shadow-color);
      }

      h4 {
        margin: 0 0 0.5rem 0;
      }
      
      p {
        margin: 0;
        font-size: 0.9rem;
        color: var(--text-secondary);
      }
    }

    .cdk-drag-preview {
      box-sizing: border-box;
      border-radius: 6px;
      box-shadow: 0 5px 5px -3px rgba(0, 0, 0, 0.2),
                  0 8px 10px 1px rgba(0, 0, 0, 0.14),
                  0 3px 14px 2px rgba(0, 0, 0, 0.12);
    }

    .cdk-drag-placeholder {
      opacity: 0;
    }

    .cdk-drag-animating {
      transition: transform 250ms cubic-bezier(0, 0, 0.2, 1);
    }
  `]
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
