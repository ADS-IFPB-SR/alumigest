import { describe, it, expect } from 'vitest';
import { render, screen } from '@testing-library/react';
import { Input } from '@/components/ui/Input';

describe('Input Component', () => {
  it('deve gerar id automático via useId conectando label e input', () => {
    render(<Input label="E-mail" placeholder="admin@alumigest.com" />);

    const input = screen.getByLabelText('E-mail');
    expect(input).toBeInTheDocument();
    expect(input.id).not.toBe('');
    expect(input).toHaveAttribute('aria-invalid', 'false');
    expect(input).not.toHaveAttribute('aria-describedby');
  });

  it('deve associar aria-invalid e aria-describedby ao erro quando id explícito for informado', () => {
    render(
      <Input
        id="campo-email"
        label="E-mail"
        required
        error="E-mail obrigatório"
      />
    );

    const input = screen.getByLabelText(/E-mail/i);
    const errorEl = screen.getByText('E-mail obrigatório');
    const requiredStar = screen.getByText('*');

    expect(requiredStar).toHaveAttribute('aria-hidden', 'true');
    expect(errorEl).toHaveAttribute('id', 'campo-email-error');
    expect(input).toHaveAttribute('aria-invalid', 'true');
    expect(input).toHaveAttribute('aria-describedby', 'campo-email-error');
  });

  it('deve renderizar endAdornment com padding pr-9 e priorizar unit quando ambos forem passados', () => {
    const { rerender } = render(
      <Input
        id="campo-senha"
        label="Senha"
        endAdornment={<button type="button">Mostrar</button>}
      />
    );

    const input = screen.getByLabelText('Senha');
    expect(input.className).toContain('pr-9');
    expect(screen.getByRole('button', { name: 'Mostrar' })).toBeInTheDocument();

    rerender(
      <Input
        id="campo-largura"
        label="Largura"
        unit="mm"
        endAdornment={<button type="button">Oculto</button>}
      />
    );

    const widthInput = screen.getByLabelText('Largura');
    expect(widthInput.className).toContain('pr-xl');
    expect(screen.getByText('mm')).toBeInTheDocument();
    expect(screen.queryByRole('button', { name: 'Oculto' })).not.toBeInTheDocument();
  });
});
