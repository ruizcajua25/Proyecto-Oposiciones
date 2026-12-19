import { barajar } from './barajar';

describe('barajar', () => {
  it('conserva los mismos elementos sin modificar la lista original', () => {
    const original = [1, 2, 3, 4, 5];
    const resultado = barajar(original);

    expect(original).toEqual([1, 2, 3, 4, 5]);
    expect([...resultado].sort()).toEqual([1, 2, 3, 4, 5]);
  });

  it('cambia el orden según el generador aleatorio', () => {
    expect(barajar([1, 2, 3, 4], () => 0)).toEqual([2, 3, 4, 1]);
  });

  it('admite listas vacías y de un elemento', () => {
    expect(barajar([])).toEqual([]);
    expect(barajar(['a'])).toEqual(['a']);
  });
});
