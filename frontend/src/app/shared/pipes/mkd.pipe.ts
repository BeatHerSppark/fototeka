import { Pipe, PipeTransform } from '@angular/core';

const FORMAT = new Intl.NumberFormat('en-US', { maximumFractionDigits: 0 });

@Pipe({ name: 'mkd' })
export class MkdPipe implements PipeTransform {
  transform(amount: number): string {
    return `${FORMAT.format(amount)} MKD`;
  }
}
