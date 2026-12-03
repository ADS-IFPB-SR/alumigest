import React from 'react';
import { Calendar, Eye, AlertCircle, Clock, Package, ChevronRight } from 'lucide-react';
import type { Order, OrderSummary } from '../../orders/types';
import { normalizeProductionStatus, type ProductionStatus } from '../types';
import { formatDate } from '../../orders/utils/formatDate';
import { getDeadlineStatus } from '../utils/deadlineUtils';
import { calculateTotalPieces } from '../utils/kanbanUtils';
import { StockAlertBadge } from '../../stock/components/StockAlertBadge';
import { useStockAlertForOrder } from '../../stock/hooks/useStock';
import type { OrderStockAlert } from '../../stock/types';

/** Mapa de próxima etapa na máquina de estados de produção */
const NEXT_STATUS_MAP: Partial<Record<ProductionStatus, { status: ProductionStatus; label: string }>> = {
  WAITING_PRODUCTION: { status: 'IN_PRODUCTION', label: 'Iniciar Produção' },
  IN_PRODUCTION:      { status: 'COMPLETED',     label: 'Finalizar' },
};

interface OrderProductionCardProps {
  order: Order | OrderSummary;
  onClickDetails: (orderId: string) => void;
  /** Callback opcional para mover o card para a próxima etapa via botão (fallback touch/mobile) */
  onMoveOrder?: (orderId: string, newStatus: ProductionStatus) => void;
  /** Status Make-to-Order opcional (injetável para testes ou fallback síncrono) */
  stockAlert?: OrderStockAlert | null;
}

export const OrderProductionCard: React.FC<OrderProductionCardProps> = ({
  order,
  onClickDetails,
  onMoveOrder,
  stockAlert: propStockAlert,
}) => {
  // Consulta o status Make-to-Order agregado de estoque (US-21.4)
  const stockAlertQuery = useStockAlertForOrder(order.id);
  const activeStockAlert = propStockAlert !== undefined ? propStockAlert : stockAlertQuery.data;

  // Monta texto descritivo do tooltip para os insumos faltantes
  let stockTooltip = '';
  if (activeStockAlert) {
    if (activeStockAlert.missingMaterials && activeStockAlert.missingMaterials.length > 0) {
      const itemsList = activeStockAlert.missingMaterials
        .map((m) => `• ${m.materialName} (déficit: ${Math.abs(m.availableQuantity)} ${m.unitMeasure})`)
        .join('\n');
      stockTooltip = `Insumos faltantes para esta O.S.:\n${itemsList}`;
    } else if (activeStockAlert.alertStatus === 'IN_STOCK') {
      stockTooltip = 'Todos os insumos estão fisicamente disponíveis para produção.';
    } else if (activeStockAlert.alertStatus === 'ORDER_POINT') {
      stockTooltip = 'Insumos disponíveis, mas no ponto de pedido.';
    }
  }

  // 1. Descobre o status atual normalizado primeiro
  const currentNormalized = normalizeProductionStatus(order.status);
  const nextStep = currentNormalized ? NEXT_STATUS_MAP[currentNormalized] ?? null : null;

  // 2. Regra de negócio de prazo de entrega
  // Se já está concluído, cancela qualquer alerta de atraso
  const deadlineStatus = currentNormalized === 'COMPLETED' 
    ? 'NORMAL' 
    : getDeadlineStatus(order.dataPrevisaoEntrega);

  // 3. Mapeamento de prioridade/urgência baseado no prazo real (Adaptado para M3)
  const alertConfig = {
    LATE: {
      label: 'Atrasado',
      color: 'bg-error-container text-on-error-container border-error/30',
      icon: <AlertCircle className="w-3 h-3 mr-1" />,
    },
    CRITICAL: {
      label: 'Prazo Crítico',
      color: 'bg-tertiary-container text-on-tertiary-container border-tertiary/30',
      icon: <Clock className="w-3 h-3 mr-1" />,
    },
    NORMAL: null,
  }[deadlineStatus];

  // Identifica total de peças lidando tanto com Order quanto com OrderSummary
  const totalPecas = calculateTotalPieces([order]);

  // Extrai iniciais do cliente para avatar fabril
  const clientInitials = (order.clienteNome || 'OS')
    .split(' ')
    .filter(Boolean)
    .slice(0, 2)
    .map((part) => part[0]?.toUpperCase())
    .join('');

  return (
    <div
      data-testid="order-production-card"
      aria-label={`Ordem de serviço ${order.codigo}`}
      className="bg-surface-container-lowest rounded-xl border border-outline-variant p-3 shadow-xs hover:shadow-md hover:border-outline transition cursor-grab active:cursor-grabbing relative group flex flex-col gap-1.5"
      draggable
      onDragStart={(e) => {
        if (e.dataTransfer) {
          e.dataTransfer.setData('text/plain', order.id);
          const normalizedStatus = normalizeProductionStatus(order.status);
          if (normalizedStatus) {
            e.dataTransfer.setData('sourceStatus', normalizedStatus);
          }
          e.dataTransfer.effectAllowed = 'move';
        }
        e.currentTarget.classList.add('opacity-50', 'scale-[0.98]');
      }}
      onDragEnd={(e) => {
        e.currentTarget.classList.remove('opacity-50', 'scale-[0.98]');
      }}
    >
      {/* 1. Header: Código da OS, Orçamento Origem e Alerta de Prazo */}
      <div className="flex items-center justify-between gap-2 min-w-0">
        <div className="flex items-center gap-1.5 flex-wrap min-w-0">
          <span className="font-bold text-on-surface text-sm tracking-tight whitespace-nowrap truncate">
            {order.codigo}
          </span>
          {order.orcamentoCodigo && (
            <span className="text-[10px] font-bold text-on-surface bg-surface-container-high px-1.5 py-0.5 rounded border border-outline-variant whitespace-nowrap shrink-0">
              {order.orcamentoCodigo}
            </span>
          )}
        </div>

        {alertConfig && (
          <span
            className={`inline-flex items-center px-2 py-0.5 rounded text-[10px] font-bold border whitespace-nowrap shrink-0 ${alertConfig.color}`}
          >
            {alertConfig.icon}
            {alertConfig.label}
          </span>
        )}
      </div>

      {/* 1b. Badge Make-to-Order (US-21.4) — linha dedicada para evitar overflow */}
      {activeStockAlert && (
        <StockAlertBadge
          status={activeStockAlert.alertStatus}
          variant="kanban"
          tooltip={stockTooltip}
        />
      )}

      {/* 2. Cliente e Esquadrias com Container Destacado */}
      <div className="space-y-0.5">
        <p className="text-xs sm:text-sm font-bold text-on-surface leading-snug truncate">
          {order.clienteNome}
        </p>

        <div className="bg-surface-container border border-outline-variant rounded-lg p-2 space-y-0.5 mt-0.5">
          {'items' in order && order.items && order.items.length > 0 ? (
            <>
              {order.items.slice(0, 2).map((item) => (
                <p key={item.id} className="text-xs text-on-surface-variant truncate flex gap-1.5">
                  <span className="font-bold text-on-surface">{item.quantidade}x</span>
                  <span>{item.descricao}</span>
                </p>
              ))}
              {order.items.length > 2 && (
                <p className="text-[10px] text-on-surface-variant opacity-80 font-medium italic">
                  + {order.items.length - 2} outro(s) item(ns)
                </p>
              )}
            </>
          ) : (
            <p className="text-xs text-on-surface-variant font-medium flex items-center gap-1.5">
              <Package className="w-3.5 h-3.5 shrink-0" />
              <span>Contém {totalPecas} {totalPecas === 1 ? 'esquadria' : 'esquadrias'}</span>
            </p>
          )}
        </div>
      </div>

      {/* 3. Rodapé do Card: Data de Aprovação, Badges e Botão Detalhes */}
      <div className="flex items-center justify-between flex-wrap gap-x-2 gap-y-1.5 pt-1.5 border-t border-outline-variant text-xs min-w-0">
        <div className="flex items-center gap-1.5 font-bold text-on-surface min-w-0" title="Data de Aprovação do Pedido">
          <Calendar className="w-3.5 h-3.5 text-on-surface-variant shrink-0" />
          <span className="font-semibold whitespace-nowrap">{formatDate(order.dataAprovacao)}</span>
        </div>

        <div className="flex items-center gap-1.5 shrink-0">
          <span
            className="px-2 py-0.5 rounded bg-surface-container text-on-surface font-bold text-[10px] border border-outline-variant shadow-2xs whitespace-nowrap shrink-0"
            title="Total de esquadrias físicas nesta O.S."
          >
            {totalPecas} {totalPecas === 1 ? 'PEÇA' : 'PEÇAS'}
          </span>

          <button
            type="button"
            onClick={() => onClickDetails(order.id)}
            aria-label={`Visualizar detalhes da ordem de serviço ${order.codigo}`}
            className="p-1 hover:text-on-surface text-on-surface-variant rounded transition hover:bg-surface-container-high shrink-0"
            title="Ver Ficha Técnica / Detalhes da O.S."
          >
            <Eye className="w-4 h-4" />
          </button>

          <span
            className="w-6 h-6 rounded-full bg-surface-container-highest text-on-surface font-bold border border-outline flex items-center justify-center text-[10px] shrink-0"
            title={`Cliente: ${order.clienteNome}`}
          >
            {clientInitials}
          </span>
        </div>

        {/* Botão de avanço rápido de etapa (M3 Primary Button) */}
        {nextStep && onMoveOrder && (
          <button
            type="button"
            id={`btn-advance-${order.id}`}
            data-testid={`btn-advance-${order.id}`}
            onClick={(e) => {
              e.stopPropagation();
              onMoveOrder(order.id, nextStep.status);
            }}
            aria-label={`${nextStep.label}: mover ordem de serviço ${order.codigo} para a próxima etapa`}
            title={nextStep.label}
            className="flex items-center gap-1 px-2.5 py-1 rounded-lg text-[11px] font-bold bg-primary text-on-primary hover:opacity-90 active:scale-95 transition-all duration-150 shrink-0 touch-manipulation select-none"
          >
            {nextStep.label}
            <ChevronRight className="w-3.5 h-3.5" />
          </button>
        )}
      </div>
    </div>
  );
};