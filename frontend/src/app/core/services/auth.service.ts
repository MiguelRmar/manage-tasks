import { Injectable, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { User } from '../models/user.model';

@Injectable({
    providedIn: 'root'
})
export class AuthService {
    private http = inject(HttpClient);
    private router = inject(Router);

    currentUser = signal<User | null>(null);

    constructor() {
        const token = localStorage.getItem('token');
        if (token) {
            this.currentUser.set({ username: 'admin' } as User);
        }
    }

    login(credentials: any): Observable<any> {
        return this.http.post<any>('/api/v1/auth/login', credentials).pipe(
            tap(res => {
                localStorage.setItem('token', res.token);
                this.currentUser.set({ username: credentials.username } as User);
                this.router.navigate(['/tasks']);
            })
        );
    }

    logout() {
        localStorage.removeItem('token');
        this.currentUser.set(null);
        this.router.navigate(['/login']);
    }

    isAuthenticated(): boolean {
        return !!localStorage.getItem('token');
    }

    getToken(): String | null {
        return localStorage.getItem('token');
    }
}
