import { Component, OnInit } from '@angular/core';
import { RequestService } from 'src/app/core/services/request.service';
import { AuthService } from 'src/app/core/services/auth.service';
import { Request } from 'src/app/core/models/request.model';

@Component({
  selector: 'app-dashboard',
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.css']
})
export class DashboardComponent implements OnInit {

  requests: Request[] = [];
  profileData: any;
  loading = true;

  totalRequests = 0;
  validatedRequests = 0;
  pendingRequests = 0;
  rejectedRequests = 0;
  constructor(
    private requestService: RequestService,
    private authService: AuthService
  ) {}

  ngOnInit(): void {
    this.authService.profileData$.subscribe((profile: any) => {
      this.profileData = profile;
      if (profile && (profile.userId || profile.id)) {
        this.loadRequests(profile.userId || profile.id);
      } else {
        this.loading = false;
      }
    });
  }

  loadRequests(userId: number): void {
    this.requestService.getAllRequests(userId).subscribe(data => {
      this.requests = data;
      this.totalRequests = data.length;
      this.validatedRequests = data.filter((r: any) => r.status === 'Validé').length;
      this.pendingRequests = data.filter((r: any) => r.status === 'Traitement' || r.status === 'En attente').length;
      this.rejectedRequests = data.filter((r: any) => r.status === 'Refusé').length;
      this.loading = false;
    });
  }
}