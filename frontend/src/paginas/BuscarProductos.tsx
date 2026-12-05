import { useState, type FormEvent } from 'react';

// Respuesta de GET /api/catalogo/productos (D2, D3): sin existencias
export type ProductoEncontrado = { id: number; nombre: string; disponible: boolean };

export function BuscarProductos() {
  const [texto, setTexto] = useState('');
  const [resultados, setResultados] = useState<ProductoEncontrado[] | null>(null);

  async function buscar(e: FormEvent) {
    e.preventDefault();
    const respuesta = await fetch(`/api/catalogo/productos?nombre=${encodeURIComponent(texto)}`);
    setResultados(await respuesta.json());
  }

  return (
    <main>
      <h1>Catálogo</h1>
      <form onSubmit={buscar}>
        <label>
          Buscar producto
          <input value={texto} onChange={(e) => setTexto(e.target.value)} />
        </label>
        <button type="submit">Buscar</button>
      </form>
      {resultados?.length === 0 && <p role="status">No encontramos productos</p>}
      {resultados && resultados.length > 0 && (
        <ul>
          {resultados.map((p) => (
            <li key={p.id}>
              {p.nombre}: {p.disponible ? 'Disponible' : 'No disponible'}
            </li>
          ))}
        </ul>
      )}
    </main>
  );
}
