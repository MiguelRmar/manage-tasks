import { Component, inject, effect } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { TaskService } from '../services/task.service';

@Component({
  selector: 'app-task-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './task-form.component.html',
  styleUrl: './task-form.component.scss'
})
export class TaskFormComponent {
  private fb = inject(FormBuilder);
  taskService = inject(TaskService);

  taskForm = this.fb.group({
    title: ['', [Validators.required, Validators.pattern(/^(?!\d+$).*$/)]],
    description: ['']
  });

  constructor() {
    effect(() => {
      const task = this.taskService.selectedTask();
      if (task) {
        this.taskForm.patchValue({
          title: task.title,
          description: task.description
        });
      } else {
        this.taskForm.reset();
      }
    });
  }

  onSubmit() {
    if (this.taskForm.valid) {
      const { title, description } = this.taskForm.value;
      const selectedTask = this.taskService.selectedTask();

      if (selectedTask) {
        this.taskService.updateTask({
          ...selectedTask,
          title: title!,
          description: description || ''
        }).subscribe(() => {
          this.taskService.selectedTask.set(null);
        });
      } else {
        this.taskService.createTask({
          title: title!,
          description: description || '',
          completed: false
        }).subscribe(() => {
          this.taskForm.reset();
        });
      }
    }
  }

  cancelEdit() {
    this.taskService.selectedTask.set(null);
  }
}
