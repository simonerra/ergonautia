import { Component } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { App } from './app';

@Component({ template: '<h2>Página de prueba</h2>' })
class TestPage {}

describe('App', () => {
  it('shows the header above the page of the route', async () => {
    await TestBed.configureTestingModule({
      imports: [App],
      providers: [provideRouter([{ path: '', component: TestPage }])],
    }).compileComponents();

    const fixture = TestBed.createComponent(App);
    await TestBed.inject(Router).navigateByUrl('/');
    await fixture.whenStable();

    const element = fixture.nativeElement as HTMLElement;
    const header = element.querySelector('header');
    const main = element.querySelector('main');
    expect(header?.textContent).toContain('Ergonautia');
    expect(main?.textContent).toContain('Página de prueba');
    expect(header!.compareDocumentPosition(main!) & Node.DOCUMENT_POSITION_FOLLOWING).toBeTruthy();
  });
});
