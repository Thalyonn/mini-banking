import { Injectable, signal } from '@angular/core';

@Injectable({
  providedIn: 'root',
})
export class Message {
  private readonly _message = signal<string | null>(null);
  readonly message = this._message.asReadonly();

  set(msg: string) {
    this._message.set(msg);
  }

  consume(): string | null {
    const msg = this._message();
    this._message.set(null);
    return msg;
  }

  clear() {
    this._message.set(null);
  }

}
