export function stripDigits(value: string): string {
  return value.replace(/\D/g, '');
}

/**
 * Formata CNPJ no padrão 00.000.000/0000-00.
 */
export function formatCnpjInput(value: string): string {
  const digits = stripDigits(value).slice(0, 14);
  if (digits.length <= 2) return digits;
  if (digits.length <= 5) return `${digits.slice(0, 2)}.${digits.slice(2)}`;
  if (digits.length <= 8) {
    return `${digits.slice(0, 2)}.${digits.slice(2, 5)}.${digits.slice(5)}`;
  }
  if (digits.length <= 12) {
    return `${digits.slice(0, 2)}.${digits.slice(2, 5)}.${digits.slice(5, 8)}/${digits.slice(8)}`;
  }
  return `${digits.slice(0, 2)}.${digits.slice(2, 5)}.${digits.slice(5, 8)}/${digits.slice(8, 12)}-${digits.slice(12)}`;
}

function normalizePhoneDigits(value: string): string {
  const digits = stripDigits(value);
  const trimmed = value.trim();
  if ((digits.length === 12 || digits.length === 13) && digits.startsWith('55') && !trimmed.startsWith('(55)')) {
    return digits.slice(2);
  }
  return digits.slice(0, 11);
}

/**
 * Formata telefone/WhatsApp brasileiro: (00) 0000-0000 ou (00) 00000-0000.
 * Remove DDI 55 ao colar números completos com 12 ou 13 dígitos.
 */
export function formatPhoneInput(value: string): string {
  const digits = normalizePhoneDigits(value);
  if (digits.length === 0) return '';
  if (digits.length <= 2) return `(${digits}`;
  if (digits.length <= 6) return `(${digits.slice(0, 2)}) ${digits.slice(2)}`;
  if (digits.length <= 10) {
    return `(${digits.slice(0, 2)}) ${digits.slice(2, 6)}-${digits.slice(6)}`;
  }
  return `(${digits.slice(0, 2)}) ${digits.slice(2, 7)}-${digits.slice(7)}`;
}

/**
 * Formata CEP no padrão 00000-000.
 */
export function formatZipCodeInput(value: string): string {
  const digits = stripDigits(value).slice(0, 8);
  if (digits.length <= 5) return digits;
  return `${digits.slice(0, 5)}-${digits.slice(5)}`;
}

/**
 * Valida dígitos verificadores do CNPJ (rejeita sequências repetidas como 00.000.000/0000-00).
 */
export function isValidCnpj(value: string): boolean {
  const digits = stripDigits(value);
  if (digits.length !== 14) return false;
  if (/^(\d)\1{13}$/.test(digits)) return false;

  const calcDigit = (base: string, weights: readonly number[]): number => {
    let sum = 0;
    for (let i = 0; i < weights.length; i += 1) {
      sum += Number(base[i]) * weights[i];
    }
    const remainder = sum % 11;
    return remainder < 2 ? 0 : 11 - remainder;
  };

  const firstWeights = [5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2] as const;
  const secondWeights = [6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2] as const;

  const firstDigit = calcDigit(digits.slice(0, 12), firstWeights);
  if (firstDigit !== Number(digits[12])) return false;

  const secondDigit = calcDigit(digits.slice(0, 13), secondWeights);
  return secondDigit === Number(digits[13]);
}