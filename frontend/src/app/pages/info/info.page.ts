import { Component } from '@angular/core';

@Component({
  selector: 'app-info-page',
  templateUrl: './info.page.html',
})
export class InfoPage {
  protected readonly grades = [
    { name: 'Like new', description: 'No visible signs of use.' },
    { name: 'Very good', description: 'Light marks you only see up close.' },
    { name: 'Good', description: 'Visible marks from normal use. Everything works.' },
    { name: 'Damaged', description: 'Scratches, dents or dust that we describe and photograph. It still takes photos.' },
    { name: 'Visibly damaged', description: 'Heavy cosmetic damage, for parts or for the brave.' },
  ];
}
