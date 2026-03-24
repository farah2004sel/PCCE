import { Component, OnInit } from '@angular/core';
import { AuthService } from 'src/app/core/services/auth.service';

@Component({
  selector: 'app-merchant-layout',
  templateUrl: './merchant-layout.component.html',
  styleUrls: ['./merchant-layout.component.css']
})
export class MerchantLayoutComponent implements OnInit {
  profileData: any;

  constructor(private authService: AuthService) {}

  ngOnInit(): void {
    this.authService.profileData$.subscribe((profile: any) => {
      this.profileData = profile;
    });
  }
}
