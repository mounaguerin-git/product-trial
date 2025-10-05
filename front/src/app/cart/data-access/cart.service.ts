import { inject, Injectable, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { catchError, Observable, of, tap, filter, switchMap } from 'rxjs';
import { Cart } from './cart.model';
import { Product } from '../../products/data-access/product.model';
import { AuthService } from '../../auth/data-access/auth.service';

@Injectable({
  providedIn: 'root'
})
export class CartService {
  private readonly path = "/api/v1/carts";

  private readonly http = inject(HttpClient);
  private authService = inject(AuthService);

  // Cart state
  private readonly _cart = signal<Cart>({ items: [], total: 0 });
  public readonly cart = this._cart.asReadonly();

  // Cart count
  public readonly itemCount = signal<number>(0);

  constructor() {
    this.authService.isAuthenticated$.pipe(
      filter(isAuthenticated => isAuthenticated),
      switchMap(() => this.loadCart())
    ).subscribe();

    if (this.authService.isLoggedIn()) {
      this.loadCart().subscribe();
    }
  }

  private loadCart(): Observable<Cart> {
    const userEmail = this.authService.currentUser()?.email;

    if (!userEmail) {
      return of({ items: [], total: 0 });
    }

    return this.http.get<Cart>(`${this.path}/${userEmail}`).pipe(
      catchError(() => of({ items: [], total: 0 })),
      tap(cart => {
        this._cart.set(cart);
        this.updateItemCount();
      })
    );
  }

  addToCart(product: Product, quantity: number = 1): Observable<boolean> {
    const userEmail = this.authService.currentUser()?.email;

    if (!userEmail) {
      return of(false);
    }

    return this.http.post<boolean>(`${this.path}/${userEmail}/products/${product.id}?quantity=${quantity}`, {}).pipe(
      catchError((err) => {
        console.log('Fail to add product to cart: ', err);
        return of(false);
      }),
      tap(() => {
        this.loadCart().subscribe();
      })
    );
  }

  removeFromCart(productId: number): Observable<boolean> {
    const userEmail = this.authService.currentUser()?.email;

    if (!userEmail) {
      return of(false);
    }

    return this.http.delete<boolean>(`${this.path}/${userEmail}/products/${productId}`).pipe(
      catchError((err) => {
        console.log('Fail to remove product from cart: ', err);
        return of(false);
      }),
      tap(() => {
        this.loadCart().subscribe();
      })
    );
  }

  clearCart(): Observable<boolean> {
    const userEmail = this.authService.currentUser()?.email;

    if (!userEmail) {
      return of(false);
    }

    return this.http.delete<any>(`${this.path}/${userEmail}/clear`).pipe(
      catchError((err) => {
        console.log('Fail to clear cart: ', err);
        return of(false);
      }),
      tap(() => {
        this._cart.set({ items: [], total: 0 });
        this.updateItemCount();
      })
    );
  }

  calculateTotal(): number {
    const items = this._cart().items;
    return items.reduce((sum, item) => sum + (item.price * item.quantity), 0);
  }

  private updateItemCount(): void {
    this.itemCount.set(
      this._cart().items.reduce((count, item) => count + item.quantity, 0)
    );
  }

  updateQuantity(productId: number, quantity: number): Observable<void> {
    const userEmail = this.authService.currentUser()?.email;
    if (!userEmail) return of(void 0);

    if (quantity <= 0) {
      this.removeFromCart(productId).subscribe();
    }

    return this.http
      .put<Cart>(
        `${this.path}/${userEmail}/products/${productId}/quantity/${quantity}`,
        {}
      )
      .pipe(
        catchError((err) => {
          console.error('Fail to update quantity: ', err);
          return this.loadCart();
        }),
        tap((cart) => {
          this._cart.set(cart);
          this.updateItemCount();
        }),
        switchMap(() => of(void 0))
      );
  }
}
