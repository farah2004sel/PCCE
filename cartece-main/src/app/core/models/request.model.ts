export interface Request {
    id?: number;
    reference: string;
    type: string;
    status: string;
    dateAdded: string;
    cardType?: string;
  }
  export interface RequestDocument {
    label: string;
    category: string;
    file: File | null;
  }
  
   