import { ComponentFixture, TestBed } from '@angular/core/testing';
import { PreguntaModel } from './pregunta.model';

describe('PreguntaModel', () => {
  let component: PreguntaModel;
  let fixture: ComponentFixture<PreguntaModel>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [PreguntaModel],
    }).compileComponents();

    fixture = TestBed.createComponent(PreguntaModel);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
