import { Injectable, signal } from '@angular/core';

@Injectable({ providedIn: 'root' })
export class ToastService {

  message = signal<string | null>(null);
  type = signal<'success' | 'error'>('success');

  showSuccess(msg: string) {
    this.type.set('success');
    this.message.set(msg);
    this.autoHide();
  }

  showError(msg: string) {
    this.type.set('error');
    this.message.set(msg);
    this.autoHide();
  }

  private autoHide() {
    setTimeout(() => {
      this.message.set(null);
    }, 4000);
  }
}
