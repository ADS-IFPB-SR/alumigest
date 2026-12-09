import { describe, it, expect } from 'vitest';
import {
  companySettingsSchema,
  formatCnpjInput,
  formatPhoneInput,
  formatZipCodeInput,
  isValidCnpj,
} from '@/features/settings';

const VALID_FORM_DATA = {
  companyName: 'Alumiportas LTDA',
  tradeName: 'Alumiportas Esquadrias e Vidros',
  cnpj: '11.222.333/0001-81',
  stateRegistration: 'Isento',
  phone: '(83) 99999-9999',
  email: 'contato@alumiportas.com.br',
  zipCode: '58800-000',
  address: 'Rua Principal, 100 - Centro',
  cityState: 'Sousa - PB',
};

describe('settingsMasks & CNPJ validation (US-50.2)', () => {
  it('deve formatar CNPJ em todos os estágios parciais e limitar a 14 dígitos', () => {
    expect(formatCnpjInput('')).toBe('');
    expect(formatCnpjInput('12')).toBe('12');
    expect(formatCnpjInput('11222')).toBe('11.222');
    expect(formatCnpjInput('11222333')).toBe('11.222.333');
    expect(formatCnpjInput('112223330001')).toBe('11.222.333/0001');
    expect(formatCnpjInput('11222333000181')).toBe('11.222.333/0001-81');
    expect(formatCnpjInput('11.222.333/0001-81999abc')).toBe('11.222.333/0001-81');
  });

  it('deve formatar telefones em estágios parciais, fixo, celular, limite e normalizar DDI 55', () => {
    expect(formatPhoneInput('')).toBe('');
    expect(formatPhoneInput('83')).toBe('(83');
    expect(formatPhoneInput('839999')).toBe('(83) 9999');
    expect(formatPhoneInput('8335211234')).toBe('(83) 3521-1234');
    expect(formatPhoneInput('83999999999')).toBe('(83) 99999-9999');
    expect(formatPhoneInput('+55 (83) 99999-9999')).toBe('(83) 99999-9999');
    expect(formatPhoneInput('558335211234')).toBe('(83) 3521-1234');
    expect(formatPhoneInput('(55) 99999-99999')).toBe('(55) 99999-9999');
    expect(formatPhoneInput('83999999999123')).toBe('(83) 99999-9999');
  });

  it('deve formatar CEP em estágios parciais e limitar a 8 dígitos', () => {
    expect(formatZipCodeInput('')).toBe('');
    expect(formatZipCodeInput('58800')).toBe('58800');
    expect(formatZipCodeInput('58800000')).toBe('58800-000');
    expect(formatZipCodeInput('58800-00099')).toBe('58800-000');
  });

  it('deve validar dígitos verificadores de CNPJ (incluindo DV 0) e rejeitar sequências repetidas/inválidas', () => {
    expect(isValidCnpj('11.222.333/0001-81')).toBe(true);
    expect(isValidCnpj('11222333000181')).toBe(true);
    // 11.222.333/0005-05 gera resto 0 (< 2) no 1º dígito verificador -> DV = 0
    expect(isValidCnpj('11.222.333/0005-05')).toBe(true);
    expect(isValidCnpj('00.000.000/0000-00')).toBe(false);
    expect(isValidCnpj('11.111.111/1111-11')).toBe(false);
    expect(isValidCnpj('11.222.333/0001-99')).toBe(false);
    expect(isValidCnpj('11.222.333/0001-80')).toBe(false);
    expect(isValidCnpj('123')).toBe(false);
  });
});

describe('companySettingsSchema (US-50.2)', () => {
  it('deve aceitar payload completo válido e campos opcionais vazios', () => {
    expect(companySettingsSchema.safeParse(VALID_FORM_DATA).success).toBe(true);
    expect(
      companySettingsSchema.safeParse({
        ...VALID_FORM_DATA,
        stateRegistration: '',
        email: '',
        zipCode: '',
      }).success
    ).toBe(true);
  });

  it('deve exigir mínimo de 2 caracteres em razão social/nome fantasia e 3 em endereço/cidade-UF', () => {
    const shortNameResult = companySettingsSchema.safeParse({
      ...VALID_FORM_DATA,
      companyName: 'A',
      tradeName: 'B',
      address: 'AB',
      cityState: 'SP',
    });

    expect(shortNameResult.success).toBe(false);
    if (!shortNameResult.success) {
      const issues = shortNameResult.error.flatten().fieldErrors;
      expect(issues.companyName?.[0]).toContain('2 caracteres');
      expect(issues.tradeName?.[0]).toContain('2 caracteres');
      expect(issues.address?.[0]).toContain('3 caracteres');
      expect(issues.cityState?.[0]).toContain('3 caracteres');
    }
  });

  it('deve rejeitar e-mail malformado como a@b..c e aceitar vazio', () => {
    expect(
      companySettingsSchema.safeParse({ ...VALID_FORM_DATA, email: 'a@b..c' }).success
    ).toBe(false);
    expect(
      companySettingsSchema.safeParse({ ...VALID_FORM_DATA, email: 'email-invalido' }).success
    ).toBe(false);
    expect(
      companySettingsSchema.safeParse({ ...VALID_FORM_DATA, email: '' }).success
    ).toBe(true);
  });
});
