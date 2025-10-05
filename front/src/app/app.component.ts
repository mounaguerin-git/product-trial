import { Component, inject } from "@angular/core";
import { Router, RouterModule } from "@angular/router";
import { SplitterModule } from 'primeng/splitter';
import { ToolbarModule } from 'primeng/toolbar';
import { PanelMenuComponent } from "./shared/ui/panel-menu/panel-menu.component";
import { CartService } from './cart/data-access/cart.service';
import { AuthService } from './auth/data-access/auth.service';
import { ToastModule } from 'primeng/toast';
import { AvatarModule } from 'primeng/avatar';
import { Button, ButtonDirective } from 'primeng/button';

@Component({
  selector: "app-root",
  templateUrl: "./app.component.html",
  styleUrls: ["./app.component.scss"],
  standalone: true,
  imports: [RouterModule, SplitterModule, ToolbarModule, PanelMenuComponent, ToastModule, AvatarModule, Button, ButtonDirective],
})
export class AppComponent {
  title = "GUERIN SHOP";

  readonly cartService = inject(CartService);
  readonly authService = inject(AuthService);
  readonly router = inject(Router);

  logout(): void {
    this.authService.logout();
    this.router.navigate(['/']);
  }
}
