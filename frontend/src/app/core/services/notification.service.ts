import { Injectable, signal } from '@angular/core';

export type NotificationType = 'success' | 'error' | 'info';

export interface Notification {
    message: string;
    type: NotificationType;
    id: number;
}

@Injectable({
    providedIn: 'root'
})
export class NotificationService {
    notifications = signal<Notification[]>([]);
    private nextId = 0;

    show(message: string, type: NotificationType = 'success') {
        const id = this.nextId++;
        this.notifications.update(prev => [...prev, { message, type, id }]);

        // Auto remove after 3 seconds
        setTimeout(() => {
            this.remove(id);
        }, 3000);
    }

    remove(id: number) {
        this.notifications.update(prev => prev.filter(n => n.id !== id));
    }
}
