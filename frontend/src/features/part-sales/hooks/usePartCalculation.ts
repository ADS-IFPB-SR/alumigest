import { useState, useEffect } from 'react';
import axios from 'axios';
import { partSaleApi } from '../services/partSaleApi';
import type { CalculatePartItemPayload, CalculatePartItemResult } from '../types/partSaleTypes';

interface UsePartCalculationProps {
  payload?: CalculatePartItemPayload | null;
  debounceMs?: number;
  enabled?: boolean;
}

function isValidCalculationPayload(
  payload?: CalculatePartItemPayload | null
): payload is CalculatePartItemPayload {
  if (!payload?.category || !payload.quantity || payload.quantity <= 0) {
    return false;
  }
  if (payload.unitPrice == null || payload.unitPrice <= 0) {
    return false;
  }
  if (payload.category === 'PROFILE') {
    return Boolean(payload.heightMm && payload.heightMm > 0);
  }
  if (payload.category === 'GLASS' || payload.category === 'FILM') {
    return Boolean(
      payload.heightMm && payload.heightMm > 0 && payload.widthMm && payload.widthMm > 0
    );
  }
  return true;
}

/**
 * Executa o pré-cálculo reativo de itens avulsos com debounce e cancelamento via `AbortController`,
 * descartando respostas atrasadas de payloads anteriores.
 */
export function usePartCalculation({
  payload,
  debounceMs = 250,
  enabled = true,
}: UsePartCalculationProps) {
  const [result, setResult] = useState<CalculatePartItemResult | null>(null);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    setResult(null);
    setError(null);

    if (!enabled || !isValidCalculationPayload(payload)) {
      setIsLoading(false);
      return;
    }

    const controller = new AbortController();
    let active = true;

    const timer = setTimeout(async () => {
      setIsLoading(true);
      try {
        const data = await partSaleApi.calculateItem(payload, {
          signal: controller.signal,
        });
        if (active) {
          setResult(data);
        }
      } catch (err) {
        if (!active || controller.signal.aborted || axios.isCancel(err)) {
          return;
        }
        setResult(null);
        setError('Não foi possível calcular o item.');
      } finally {
        if (active) {
          setIsLoading(false);
        }
      }
    }, debounceMs);

    return () => {
      active = false;
      clearTimeout(timer);
      controller.abort();
    };
  }, [payload, debounceMs, enabled]);

  return {
    calculation: result,
    isLoading,
    error,
  };
}