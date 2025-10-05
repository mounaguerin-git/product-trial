import { Component, inject, OnInit, signal } from "@angular/core";
import { Product } from "app/products/data-access/product.model";
import { ProductsService } from "app/products/data-access/products.service";
import { ProductFormComponent } from '../../ui/product-form/product-form.component';
import { DialogModule } from 'primeng/dialog';
import { ButtonModule } from 'primeng/button';
import { CardModule } from 'primeng/card';
import { DataViewModule } from 'primeng/dataview';
import { DropdownModule } from 'primeng/dropdown';
import { FormsModule } from '@angular/forms';
import { ProductItemComponent } from '../product-item/product-item.component';
import { AdminOnlyDirective } from '../../../auth/directive/admin-only.directive';

const emptyProduct: Product = {
  id: 0,
  code: "",
  name: "",
  description: "",
  image: "",
  category: "",
  price: 0,
  quantity: 0,
  internalReference: "",
  shellId: 0,
  inventoryStatus: "INSTOCK",
  rating: 0,
  createdAt: 0,
  updatedAt: 0,
};

@Component({
  selector: 'app-product-list',
  templateUrl: './product-list.component.html',
  styleUrls: ['./product-list.component.scss'],
  standalone: true,
  imports: [DataViewModule, CardModule, ButtonModule, DialogModule, ProductFormComponent, DropdownModule, FormsModule, ProductItemComponent, AdminOnlyDirective],
})
export class ProductListComponent implements OnInit {
  private readonly productsService = inject(ProductsService);

  readonly products = this.productsService.products;
  readonly totalElements = this.productsService.totalElements;

  currentPage = 0;
  pageSize = 10;
  pageSizeOptions = [
    { label: '5', value: 5 },
    { label: '10', value: 10 },
    { label: '20', value: 20 },
    { label: '30', value: 30 }
  ];

  isDialogVisible = false;
  isCreation = false;
  readonly editedProduct = signal<Product>(emptyProduct);

  ngOnInit(): void {
    this.loadProducts();
  }

  loadProducts(): void {
    this.productsService.get(this.currentPage, this.pageSize).subscribe();
  }

  onPageChange(event: any): void {
    this.currentPage = event.first / event.rows;
    this.pageSize = event.rows;
    this.loadProducts();
  }

  onPageSizeChange(event: any): void {
    this.pageSize = event.value;
    this.currentPage = 0;
    this.loadProducts();
  }

  onCreate(): void {
    this.isCreation = true;
    this.editedProduct.set({} as Product);
    this.isDialogVisible = true;
  }

  onUpdate(product: Product): void {
    this.isCreation = false;
    this.editedProduct.set({...product});
    this.isDialogVisible = true;
  }

  public onSave(product: Product) {
    this.productsService.createOrUpdate(product).subscribe();
    this.closeDialog();
  }

  onCancel(): void {
    this.closeDialog();
  }

  closeDialog(): void {
    this.isDialogVisible = false;
  }

  onDelete(product: Product): void {
    this.productsService.delete(product.id).subscribe();
  }
}
