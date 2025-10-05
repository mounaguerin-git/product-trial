import { Directive, inject, OnInit, TemplateRef, ViewContainerRef } from '@angular/core';
import { AuthService } from '../data-access/auth.service';

@Directive({
  selector: '[adminOnly]',
  standalone: true
})
export class AdminOnlyDirective implements OnInit {
  private authService = inject(AuthService);
  private templateRef = inject(TemplateRef<any>);
  private viewContainer = inject(ViewContainerRef);

  ngOnInit(): void {
    this.updateView();
  }

  private updateView(): void {
    this.viewContainer.clear();

    if (this.authService.isAdmin()) {
      this.viewContainer.createEmbeddedView(this.templateRef);
    }
  }
}
