import { afterNextRender, Component, inject } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { ServerStatusService } from '@fototeka/core/services/server-status.service';
import { ToastService } from '@fototeka/core/services/toast.service';
import { CartStore } from '@fototeka/core/stores/cart.store';
import { FooterComponent } from './layout/footer/footer.component';
import { HeaderComponent } from './layout/header/header.component';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, HeaderComponent, FooterComponent],
  templateUrl: './app.html',
})
export class App {
  protected readonly toast = inject(ToastService);
  protected readonly server = inject(ServerStatusService);

  constructor() {
    const cart = inject(CartStore);
    afterNextRender(() => cart.load().subscribe());
  }
}
