import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { afterEach, expect, test, vi } from 'vitest';
import { BuscarProductos, type ProductoEncontrado } from './BuscarProductos';

function respuestaDeLaApi(productos: ProductoEncontrado[]) {
  vi.stubGlobal('fetch', vi.fn().mockResolvedValue({ json: async () => productos }));
}

afterEach(() => vi.unstubAllGlobals());

async function buscar(texto: string) {
  render(<BuscarProductos />);
  await userEvent.type(screen.getByLabelText('Buscar producto'), texto);
  await userEvent.click(screen.getByRole('button', { name: 'Buscar' }));
}

// Tarea 6.1 · escenario "Ningún producto coincide": la API responde [] → aviso
test('muestra "No encontramos productos" si la API responde []', async () => {
  respuestaDeLaApi([]);
  await buscar('xyz');
  expect(await screen.findByText('No encontramos productos')).toBeInTheDocument();
  expect(fetch).toHaveBeenCalledWith('/api/catalogo/productos?nombre=xyz');
});

// Tarea 6.1: cada producto como disponible o no disponible
test('muestra cada producto como disponible o no disponible', async () => {
  respuestaDeLaApi([
    { id: 1, nombre: 'Camiseta Azul', disponible: true },
    { id: 2, nombre: 'Camiseta roja', disponible: false },
  ]);
  await buscar('camiseta');
  expect(await screen.findByText('Camiseta Azul: Disponible')).toBeInTheDocument();
  expect(screen.getByText('Camiseta roja: No disponible')).toBeInTheDocument();
  expect(screen.queryByText('No encontramos productos')).not.toBeInTheDocument();
});
