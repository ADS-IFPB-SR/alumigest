import React, { useId, type ReactNode } from 'react';

interface InputProps extends React.InputHTMLAttributes<HTMLInputElement> {
  readonly label: string;
  readonly error?: string;
  readonly unit?: string;
  readonly endAdornment?: ReactNode;
}

function resolveRightPaddingClass(unit?: string, endAdornment?: ReactNode): string {
  if (unit) {
    return 'pr-xl';
  }
  if (endAdornment) {
    return 'pr-9';
  }
  return '';
}

export const Input = React.forwardRef<HTMLInputElement, InputProps>(
  ({ label, error, unit, endAdornment, className = '', id, ...props }, ref) => {
    const generatedId = useId();
    const inputId = id ?? generatedId;
    const errorId = error ? `${inputId}-error` : undefined;
    const rightPaddingClass = resolveRightPaddingClass(unit, endAdornment);

    return (
      <div className="flex flex-col gap-xs w-full">
        <label htmlFor={inputId} className="font-label-bold text-label-bold text-on-surface text-xs">
          {label}
          {props.required && (
            <span aria-hidden="true" className="text-error ml-[2px]">
              *
            </span>
          )}
        </label>
        <div className="relative">
          <input
            ref={ref}
            id={inputId}
            className={`w-full px-sm py-xs bg-surface-container-low border ${
              error ? 'border-error' : 'border-outline-variant'
            } rounded-sm font-body-sm text-body-sm text-on-surface focus:border-primary focus:border-2 focus:outline-none focus:ring-0 transition-all ${rightPaddingClass} ${className}`}
            {...props}
            aria-invalid={props['aria-invalid'] ?? Boolean(error)}
            aria-describedby={props['aria-describedby'] ?? errorId}
          />
          {unit && (
            <span className="absolute right-sm top-1/2 -translate-y-1/2 font-data-mono text-data-mono text-on-surface-variant pointer-events-none text-xs">
              {unit}
            </span>
          )}
          {!unit && endAdornment && (
            <div className="absolute right-sm top-1/2 -translate-y-1/2 flex items-center">
              {endAdornment}
            </div>
          )}
        </div>
        {error && (
          <span id={errorId} className="font-body-sm text-body-sm text-error">
            {error}
          </span>
        )}
      </div>
    );
  }
);
Input.displayName = 'Input';
