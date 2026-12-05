import { useEffect, type ChangeEvent } from 'react';
import { useForm, type ChangeHandler } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { Input } from '@/components/ui/Input';
import { Button } from '@/components/ui/Button';
import {
  companySettingsSchema,
  type CompanySettingsFormValues,
} from '../schemas/companySettingsSchema';
import {
  formatCnpjInput,
  formatPhoneInput,
  formatZipCodeInput,
  stripDigits,
} from '../utils/settingsMasks';
import type { CompanySettings, CompanySettingsRequest } from '../types/settingsTypes';
import { CompanyHeaderPreview } from './CompanyHeaderPreview';

interface CompanySettingsFormProps {
  readonly initialData: CompanySettings;
  readonly isSaving: boolean;
  readonly onSubmit: (payload: CompanySettingsRequest) => void;
}

function applyMaskWithCursor(
  input: HTMLInputElement,
  formatter: (value: string) => string
): string {
  const rawValue = input.value;
  const selectionStart = input.selectionStart ?? rawValue.length;
  const digitsBeforeCursor = stripDigits(rawValue.slice(0, selectionStart)).length;
  const formatted = formatter(rawValue);

  let nextCursor = 0;
  let countedDigits = 0;
  while (nextCursor < formatted.length && countedDigits < digitsBeforeCursor) {
    if (/\d/.test(formatted[nextCursor])) {
      countedDigits += 1;
    }
    nextCursor += 1;
  }

  requestAnimationFrame(() => {
    if (document.activeElement === input) {
      input.setSelectionRange(nextCursor, nextCursor);
    }
  });

  return formatted;
}

function toFormValues(data: CompanySettings): CompanySettingsFormValues {
  return {
    companyName: data.companyName ?? '',
    tradeName: data.tradeName ?? '',
    cnpj: formatCnpjInput(data.cnpj ?? ''),
    stateRegistration: data.stateRegistration ?? '',
    phone: formatPhoneInput(data.phone ?? ''),
    email: data.email ?? '',
    zipCode: formatZipCodeInput(data.zipCode ?? ''),
    address: data.address ?? '',
    cityState: data.cityState ?? '',
  };
}

function handleMaskedInputChange(
  event: ChangeEvent<HTMLInputElement>,
  formatter: (value: string) => string,
  onFieldChange: ChangeHandler
): void {
  event.target.value = applyMaskWithCursor(event.target, formatter);
  void onFieldChange(event);
}

export function CompanySettingsForm({
  initialData,
  isSaving,
  onSubmit,
}: Readonly<CompanySettingsFormProps>) {
  const {
    register,
    handleSubmit,
    reset,
    watch,
    formState: { errors, isDirty },
  } = useForm<CompanySettingsFormValues>({
    resolver: zodResolver(companySettingsSchema),
    defaultValues: toFormValues(initialData),
  });

  const cnpjRegistration = register('cnpj');
  const phoneRegistration = register('phone');
  const zipCodeRegistration = register('zipCode');

  useEffect(() => {
    reset(toFormValues(initialData));
  }, [initialData, reset]);

  const watchedValues = watch();

  const handleFormSubmit = (values: CompanySettingsFormValues) => {
    if (isSaving) return;
    onSubmit({
      companyName: values.companyName.trim(),
      tradeName: values.tradeName.trim(),
      cnpj: values.cnpj.trim(),
      stateRegistration: values.stateRegistration?.trim() || '',
      phone: values.phone.trim(),
      email: values.email?.trim() || '',
      zipCode: values.zipCode?.trim() || '',
      address: values.address.trim(),
      cityState: values.cityState.trim(),
    });
  };

  return (
    <div className="grid grid-cols-1 xl:grid-cols-12 gap-md items-start">
      <form
        onSubmit={handleSubmit(handleFormSubmit)}
        noValidate
        className="xl:col-span-7 rounded-xl border border-outline-variant bg-surface-container-lowest dark:bg-surface-container-low p-md shadow-sm space-y-md"
      >
        <div className="border-b border-outline-variant pb-sm">
          <h3 className="font-headline text-base font-bold text-on-surface">
            Dados Cadastrais da Empresa
          </h3>
          <p className="text-xs text-secondary mt-xs">
            As alterações passam a valer para todos os novos documentos PDF e etiquetas gerados.
          </p>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-2 gap-md">
          <div className="md:col-span-2">
            <Input
              id="settings-company-name"
              data-cy="settings-company-name"
              label="Razão Social"
              required
              placeholder="Ex: Alumiportas LTDA"
              aria-invalid={Boolean(errors.companyName)}
              error={errors.companyName?.message}
              {...register('companyName')}
            />
          </div>

          <div className="md:col-span-2">
            <Input
              id="settings-trade-name"
              data-cy="settings-trade-name"
              label="Nome Fantasia"
              required
              placeholder="Ex: Alumiportas Esquadrias e Vidros"
              aria-invalid={Boolean(errors.tradeName)}
              error={errors.tradeName?.message}
              {...register('tradeName')}
            />
          </div>

          <div>
            <Input
              id="settings-cnpj"
              data-cy="settings-cnpj"
              label="CNPJ"
              required
              placeholder="00.000.000/0000-00"
              aria-invalid={Boolean(errors.cnpj)}
              error={errors.cnpj?.message}
              {...cnpjRegistration}
              onChange={(e) =>
                handleMaskedInputChange(e, formatCnpjInput, cnpjRegistration.onChange)
              }
            />
          </div>

          <div>
            <Input
              id="settings-state-registration"
              data-cy="settings-state-registration"
              label="Inscrição Estadual (Opcional)"
              placeholder="Ex: Isento ou número da IE"
              aria-invalid={Boolean(errors.stateRegistration)}
              error={errors.stateRegistration?.message}
              {...register('stateRegistration')}
            />
          </div>

          <div>
            <Input
              id="settings-phone"
              data-cy="settings-phone"
              label="Telefone / WhatsApp"
              required
              placeholder="(83) 99999-9999"
              aria-invalid={Boolean(errors.phone)}
              error={errors.phone?.message}
              {...phoneRegistration}
              onChange={(e) =>
                handleMaskedInputChange(e, formatPhoneInput, phoneRegistration.onChange)
              }
            />
          </div>

          <div>
            <Input
              id="settings-email"
              data-cy="settings-email"
              label="E-mail"
              type="email"
              placeholder="contato@empresa.com.br"
              aria-invalid={Boolean(errors.email)}
              error={errors.email?.message}
              {...register('email')}
            />
          </div>

          <div>
            <Input
              id="settings-zip-code"
              data-cy="settings-zip-code"
              label="CEP"
              placeholder="00000-000"
              aria-invalid={Boolean(errors.zipCode)}
              error={errors.zipCode?.message}
              {...zipCodeRegistration}
              onChange={(e) =>
                handleMaskedInputChange(e, formatZipCodeInput, zipCodeRegistration.onChange)
              }
            />
          </div>

          <div>
            <Input
              id="settings-city-state"
              data-cy="settings-city-state"
              label="Cidade / UF"
              required
              placeholder="Ex: Sousa - PB"
              aria-invalid={Boolean(errors.cityState)}
              error={errors.cityState?.message}
              {...register('cityState')}
            />
          </div>

          <div className="md:col-span-2">
            <Input
              id="settings-address"
              data-cy="settings-address"
              label="Endereço Completo"
              required
              placeholder="Ex: Rua Principal, 100 - Centro"
              aria-invalid={Boolean(errors.address)}
              error={errors.address?.message}
              {...register('address')}
            />
          </div>
        </div>

        <div className="flex flex-wrap items-center justify-end gap-sm border-t border-outline-variant pt-sm">
          <Button
            type="button"
            variant="ghost"
            disabled={!isDirty || isSaving}
            onClick={() => reset(toFormValues(initialData))}
            data-cy="settings-reset-button"
          >
            Descartar alterações
          </Button>
          <Button
            type="submit"
            variant="primary"
            icon="save"
            disabled={isSaving}
            data-cy="settings-save-button"
          >
            {isSaving ? 'Salvando...' : 'Salvar Dados da Empresa'}
          </Button>
        </div>
      </form>

      <div className="xl:col-span-5 xl:sticky xl:top-md">
        <CompanyHeaderPreview
          values={watchedValues}
          updatedAt={initialData.updatedAt}
        />
      </div>
    </div>
  );
}