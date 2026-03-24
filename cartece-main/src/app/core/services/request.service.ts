import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { environment } from 'src/environments/environment.development';
import { Request } from '../models/request.model';
import { AuthService } from './auth.service';

@Injectable({
  providedIn: 'root'
})
export class RequestService {
  constructor(private http: HttpClient, private authService: AuthService) {}

  private getAuthHeaders(): { headers: HttpHeaders } {
    let token = this.authService.getToken();
    if (!token) {
      // Fallback in case authService returns null but it's physically in localStorage
      // We don't decrypt here because it's best handled by AuthService, but just in case
      token = localStorage.getItem('token');
    }
    
    return {
      headers: new HttpHeaders({
        'Authorization': `Bearer ${token}`
      })
    };
  }

  getAllRequests(userId: number): Observable<Request[]> {
    return this.http.get<Request[]>(`${environment.apiUrl}/v1/requests/user/${userId}`, this.getAuthHeaders());
  }

  submitRequest(userId: number, formData: FormData): Observable<any> {
    return this.http.post(`${environment.apiUrl}/v1/requests/create/${userId}`, formData, this.getAuthHeaders());
  }
}