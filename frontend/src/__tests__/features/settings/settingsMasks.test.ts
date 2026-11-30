import { describe, it, expect } from 'vitest';
import {
  formatCnpjInput,
  formatPhoneInput,
  formatZipCodeInput,
  isValidCnpj,
} from '@/features/settings';

describe('settingsMasks & CNPJ validation (US-50.2)', () => {
  it('deve formatar CNPJ corretamente e limitar a 14 dígitos', () => {
    expect(formatCnpjInput('11222333000181')).toBe('11.222.333/0001-81');
    expect(formatCnpjInput('11222333000181999')).toBe('11.222.333/0001-81');
    expect(formatCnpjInput('11222')).toBe('11.222');
  });

  it('deve formatar telefones fixos (10 dígitos) e celulares/WhatsApp (11 dígitos)', () => {
    expect(formatPhoneInput('8335211234')).toBe('(83) 3521-1234');
    expect(formatPhoneInput('83999999999')).toBe('(83) 99999-9999');
    expect(formatPhoneInput('')).toBe('');
  });

  it('deve formatar CEP no padrão 00000-000', () => {
    expect(formatZipCodeInput('58800000')).toBe('58800-000');
    expect(formatZipCodeInput('58800')).toBe('58800');
  });

  it('deve validar dígitos verificadores de CNPJ e rejeitar inválidos', () => {
    expect(isValidCnpj('11.222.333/0001-81')).toBe(true);
    expect(isValidCnpj('11222333000181')).toBe(true);
    expect(isValidCnpj('00.000.000/0000-00')).toBe(false);
    expect(isValidCnpj('11.222.333/0001-99')).toBe(false);
    expect(isValidCnpj('123')).toBe(false);
  });
});