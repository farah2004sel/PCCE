import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../../../core/services/auth.service';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { ToastrService } from 'ngx-toastr';
import { forkJoin, of } from 'rxjs';
import { catchError } from 'rxjs/operators';

interface Nationalite {
  id: number;
  nom: string;
  code?: string;
  flagUrl?: string;
}

@Component({
  selector: 'app-edit-profile',
  templateUrl: './edit-profile.component.html',
  styleUrls: ['./edit-profile.component.css']
})
export class EditProfileComponent implements OnInit {

  profileForm!: FormGroup;
  nationalites: Nationalite[] = [];
  loading = false;
  isNew = true;
  userId!: number;

  constructor(
    private fb: FormBuilder,
    private authService: AuthService,
    private router: Router,
    private toastr: ToastrService
  ) {}

  ngOnInit(): void {

    this.userId = this.authService.getProfileData()?.id!;

    this.profileForm = this.fb.group({
      typePersonne: ['physique', Validators.required],
      societe: [''],
      repName: ['', Validators.required],
      birthDate: ['', Validators.required],
      birthPlace: ['', Validators.required],
      residenceDate: ['', Validators.required],
      address: ['', Validators.required],
      nationaliteId: [null, Validators.required],
      legalForm: [''],
      repNationality: ['']
    });


    
    const requests = {
      nationalites: this.authService.getAllNationalites(),
      profile: this.userId ? this.authService.getProfile(this.userId).pipe(
        catchError(err => {
          const basicUser = this.authService.getProfileData();
          // Construct a fallback profile matching the expected structure
          return of({
            id: null,
            typePersonne: 'physique',
            societe: null,
            repName: (basicUser?.userFirstName || '') + ' ' + (basicUser?.userLastName || ''),
            nationaliteId: basicUser?.nationaliteId,
            birthDate: null,
            birthPlace: null,
            residenceDate: null,
            address: null,
            legalForm: null,
            repNationality: null
          });
        })
      ) : of(null)
    };

    forkJoin(requests).subscribe({
      next: (results: { nationalites: any[], profile: any }) => {
        // Handle nationalities
        this.nationalites = results.nationalites.map((n: any) => ({
          ...n,
          id: Number(n.id),
          flagUrl: n.code
            ? `assets/flags/${n.code.toLowerCase()}.png`
            : 'assets/flags/no-flag.png'
        }));

        // Handle profile
        const data = results.profile;
        if (data) {
          this.isNew = !data.id;
          const natId = data.nationaliteId ? Number(data.nationaliteId) : null;

          // Use a tiny timeout to ensure mat-select has rendered options
          setTimeout(() => {
            this.profileForm.patchValue({
              typePersonne: data.typePersonne || 'physique',
              societe: data.societe || '',
              repName: data.repName || '',
              birthDate: data.birthDate || '',
              birthPlace: data.birthPlace || '',
              residenceDate: data.residenceDate || '',
              address: data.address || '',
              nationaliteId: natId,
              legalForm: data.legalForm || '',
              repNationality: data.repNationality || ''
            });
          }, 100);
        }
      },
      error: (err) => {
        console.error('Error loading profile data:', err);
        // Load nationalities even if profile fails
        this.authService.getAllNationalites().subscribe((data: any[]) => {
            this.nationalites = data.map((n: any) => ({
                ...n,
                id: Number(n.id),
                flagUrl: n.code ? `assets/flags/${n.code.toLowerCase()}.png` : 'assets/flags/no-flag.png'
            }));
        });
      }
    });
  }

  selectedFiles: { [key: string]: File } = {};

  onFileSelected(event: any, fieldName: string) {
    const file = event.target.files[0];
    if (file && file.type === 'application/pdf') {
      this.selectedFiles[fieldName] = file;
    } else if (file) {
      this.toastr.warning('Seuls les fichiers PDF sont autorisés', 'Attention');
      event.target.value = '';
    }
  }

  save(): void {
    if (this.profileForm.invalid) {
      this.profileForm.markAllAsTouched();
      return;
    }

    const payload = this.profileForm.value;
    this.loading = true;

    const obs = this.isNew
      ? this.authService.createProfile(this.userId, payload)
      : this.authService.updateProfile(this.userId, payload);

    obs.subscribe({
      next: () => {
        if (Object.keys(this.selectedFiles).length > 0) {
          const formData = new FormData();
          for (const key of Object.keys(this.selectedFiles)) {
            formData.append(key, this.selectedFiles[key]);
          }

          this.authService.uploadProfileDocuments(this.userId, formData).subscribe({
            next: () => {
              this.loading = false;
              this.toastr.success('Profil et documents enregistrés avec succès');
              this.router.navigate(['/accueil/commercant/dashboard']);
            },
            error: () => {
              this.loading = false;
              this.toastr.warning('Profil enregistré, mais erreur lors du téléchargement des documents');
              this.router.navigate(['/accueil/commercant/dashboard']);
            }
          });
        } else {
          this.loading = false;
          this.toastr.success('Profil enregistré avec succès');
          this.router.navigate(['/accueil/commercant/dashboard']);
        }
      },
      error: () => {
        this.loading = false;
        this.toastr.error('Erreur serveur');
      }
    });
  }

}