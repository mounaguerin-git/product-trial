import { Component, inject, input, output } from '@angular/core';
import { CommonModule, CurrencyPipe, DatePipe } from '@angular/common';
import { ButtonModule } from 'primeng/button';
import { CardModule } from 'primeng/card';
import { Product } from 'app/products/data-access/product.model';
import { CartService } from '../../../cart/data-access/cart.service';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';
import { AdminOnlyDirective } from '../../../auth/directive/admin-only.directive';

@Component({
  selector: 'app-product-item',
  templateUrl: './product-item.component.html',
  styleUrls: ['./product-item.component.scss'],
  standalone: true,
  imports: [CommonModule, CardModule, ButtonModule, CurrencyPipe, DatePipe, ToastModule, AdminOnlyDirective]
})
export class ProductItemComponent {
  private readonly cartService = inject(CartService);
  private readonly messageService = inject(MessageService);

  product = input.required<Product>();

  update = output<Product>();
  delete = output<Product>();

  onUpdate(): void {
    this.update.emit(this.product());
  }

  onDelete(): void {
    this.delete.emit(this.product());
  }

  addToCart(): void {
    if (this.product().inventoryStatus === 'OUTOFSTOCK') {
      this.messageService.add({
        severity: 'error',
        summary: 'Erreur',
        detail: 'Ce produit est en rupture de stock'
      });
      return;
    }

    this.cartService.addToCart(this.product()).subscribe({
      next: () => {
        this.messageService.add({
          severity: 'success',
          summary: 'Succès',
          detail: `${this.product().name} ajouté au panier`
        });
      },
      error: () => {
        this.messageService.add({
          severity: 'error',
          summary: 'Erreur',
          detail: 'Impossible d\'ajouter ce produit au panier'
        });
      }
    });
  }

  getRatingStars(rating: number): number[] {
    return Array(Math.min(rating, 5)).fill(0);
  }
}
