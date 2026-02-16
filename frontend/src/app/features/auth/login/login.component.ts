import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../../core/services/auth.service';

@Component({
    selector: 'app-login',
    standalone: true,
    imports: [CommonModule, FormsModule],
    templateUrl: './login.component.html',
    styleUrls: ['./login.component.scss']
})
export class LoginComponent {
    authService = inject(AuthService);
    credentials = { username: '', password: '' };
    error = '';

    onSubmit() {
        this.authService.login(this.credentials).subscribe({
            error: () => this.error = 'Credenciales inválidas'
        });
    }
}
