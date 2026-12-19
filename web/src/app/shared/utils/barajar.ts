/** Devuelve una copia de la lista en orden aleatorio (Fisher-Yates); no modifica la original. */
export function barajar<T>(elementos: readonly T[], aleatorio: () => number = Math.random): T[] {
  const copia = [...elementos];
  for (let i = copia.length - 1; i > 0; i--) {
    const j = Math.floor(aleatorio() * (i + 1));
    [copia[i], copia[j]] = [copia[j], copia[i]];
  }
  return copia;
}
