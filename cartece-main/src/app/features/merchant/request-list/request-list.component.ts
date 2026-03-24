import { Component, OnInit } from '@angular/core';
import { Request } from 'src/app/core/models/request.model';
import { RequestService } from 'src/app/core/services/request.service';
import { AuthService } from 'src/app/core/services/auth.service';

@Component({
  selector: 'app-request-list',
  templateUrl: './request-list.component.html',
  styleUrls: ['./request-list.component.css']
})
export class RequestListComponent implements OnInit {

  requests: Request[] = [];

  constructor(
    private requestService: RequestService,
    private authService: AuthService
  ) {}

  ngOnInit(): void {
    this.authService.profileData$.subscribe((profile: any) => {
      if (profile && (profile.userId || profile.id)) {
        this.loadRequests(profile.userId || profile.id);
      }
    });
  }

  loadRequests(userId: number): void {
    this.requestService.getAllRequests(userId).subscribe(data => {
      this.requests = data;
    });
  }
}