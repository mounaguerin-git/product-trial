import { Routes } from "@angular/router";
import { HomeComponent } from "./shared/features/home/home.component";
import { LoginPageComponent } from './auth/features/login-page/login-page.component';
import { RegisterPageComponent } from './auth/features/register-page/register-page.component';
import { AuthService } from './auth/data-access/auth.service';
import { authGuard } from './auth/guards/auth.guard';

export const APP_ROUTES: Routes = [
  {
    path: "home",
    component: HomeComponent,
  },
  { path: 'login', component: LoginPageComponent },
  { path: 'register', component: RegisterPageComponent },
  {
    path: "products",
    canActivate: [authGuard],
    loadChildren: () =>
      import("./products/products.routes").then((m) => m.PRODUCTS_ROUTES)
  },
  {
    path: 'cart',
    canActivate: [authGuard],
    loadComponent: () => import('./cart/features/cart-page/cart-page.component')
      .then(m => m.CartPageComponent),
    title: 'Votre panier'
  },
  {
    path: 'contact',
    canActivate: [authGuard],
    loadComponent: () => import('./contact/features/contact-page/contact-page.component')
      .then(m => m.ContactPageComponent),
    title: 'Contact'
  },
  { path: "", redirectTo: "home", pathMatch: "full" },
];
