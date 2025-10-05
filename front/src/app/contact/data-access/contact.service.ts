import { Injectable } from '@angular/core';
import { Observable, of } from 'rxjs';
import { ContactRequest } from './contact.model';

@Injectable({
  providedIn: 'root'
})
export class ContactService {

  submitContactRequest(request: ContactRequest): Observable<boolean> {
    return of(true);
  }
}
