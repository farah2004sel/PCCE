import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../../../core/services/auth.service';
import { RequestService } from 'src/app/core/services/request.service';
import { RequestDocument } from 'src/app/core/models/request.model';

@Component({
  selector: 'app-new-request',
  templateUrl: './new-request.component.html',
  styleUrls: ['./new-request.component.css']
})
export class NewRequestComponent implements OnInit {

  personType: string = 'physique';
  requestCategory: 'physique' | 'morale' | 'marches' = 'physique';
  cardType: string = 'Première demande';
  documents: RequestDocument[] = [];
  profileData: any;  
  fullProfile: any;
  nationalites: any[] = [];
  nationalityName: string = '';
  loading = false;

  constructor(
    private authService: AuthService,
    private requestService: RequestService,
    private router: Router
  ) {}

  ngOnInit(): void {
     this.authService.profileData$.subscribe((data: any) => {
      this.profileData = data;
      const userId = this.profileData?.userId || this.profileData?.id;
      if (userId) {
        this.authService.getProfile(userId).subscribe(profile => {
          this.fullProfile = profile;
          if (this.nationalites.length > 0) {
            this.setNationalityName();
          }
        });
      }
    });

    this.authService.getAllNationalites().subscribe(nats => {
       this.nationalites = nats;
       if (this.fullProfile) {
         this.setNationalityName();
       }
    });

    this.updateDocumentList();
  }

  setNationalityName() {
    const nat = this.nationalites.find(n => n.id === this.fullProfile?.nationaliteId);
    if (nat) {
      this.nationalityName = nat.nom;
    }
  }

   updateDocumentList() {
    let baseDocs: any[] = [];

    if (this.requestCategory === 'physique') {
      baseDocs = [
        { label: 'Formulaire de demande signé', category: 'Administratif', file: null },
        { label: 'Extrait de casier judiciaire (B3)', category: 'Spécifique', file: null },
        { label: 'Contrat de location du local (après approbation si non-résident)', category: 'Spécifique', file: null }
      ];
    } else if (this.requestCategory === 'morale') {
      baseDocs = [
        { label: 'Formulaire de demande', category: 'Administratif', file: null },
        { label: 'Statuts de la société', category: 'Spécifique', file: null },
        { label: 'Procès-verbal représentant légal', category: 'Spécifique', file: null },
        { label: 'Casier judiciaire du représentant légal', category: 'Spécifique', file: null },
        { label: 'Certificat de non-faillite', category: 'Autres', file: null }
      ];
    } else if (this.requestCategory === 'marches') {
      baseDocs = [
        { label: 'Attestation identité responsable (nom, prénom, adresse)', category: 'Identité', file: null },
        { label: 'Copies des contrats des marchés', category: 'Spécifique', file: null },
        { label: 'Contrat de location (si accord validé)', category: 'Spécifique', file: null }
      ];
    }

    if (this.cardType === 'Renouvellement') {
      baseDocs = [
        ...baseDocs,
        { label: 'Copie ancienne carte commerçant', category: 'Renouvellement', file: null },
        { label: 'Attestation de situation fiscale', category: 'Renouvellement', file: null },
        { label: 'Certificat de non-faillite (si demandé)', category: 'Renouvellement', file: null }
      ];
    }

    this.documents = baseDocs;
  }

  onCategoryChange() {
    this.updateDocumentList();
  }

   onFileSelected(event: any, index: number) {
    const file = event.target.files[0];
    if (file?.type === 'application/pdf') {
      this.documents[index].file = file;
    } else {
      alert('Seuls les fichiers PDF sont autorisés.');
    }
  }

   submitRequest() {
    const formData = new FormData();
    formData.append('category', this.requestCategory);
    if (this.cardType) formData.append('cardType', this.cardType);

    this.documents.forEach(doc => {
      if (doc.file) formData.append('files', doc.file);
    });

    this.loading = true;
    const userId = this.profileData?.userId || this.profileData?.id;
    this.requestService.submitRequest(userId, formData).subscribe({
      next: () => {
        this.loading = false;
        this.router.navigate(['/accueil/commercant/dashboard']);
      },
      error: () => {
        this.loading = false;
      }
    });
  }

   cancel() {
    this.router.navigate(['/merchant/dashboard']);
  }
}