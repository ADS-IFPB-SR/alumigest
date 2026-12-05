import type { KeyboardEvent } from 'react';
import { NavLink, useLocation, useNavigate } from 'react-router-dom';
import { useOptionalAuth } from '@/features/auth/hooks/useAuth';

interface NavItem {
  readonly path: string;
  readonly label: string;
  readonly icon: string;
  readonly badge?: string;
}

const navItems: readonly NavItem[] = [
  { path: '/orcamentos', label: 'Orçamentos', icon: 'receipt_long' },
  { path: '/ordens-servico', label: 'Ordens de Serviço', icon: 'assignment' },
  { path: '/producao', label: 'Produção (Kanban)', icon: 'precision_manufacturing' },
  {
    path: '/catalogo',
    label: 'Catálogo & Estoque',
    icon: 'inventory_2',
    badge: 'Unificado',
  },
  { path: '/vendas/avulsa', label: 'Venda Avulsa', icon: 'shopping_cart' },
  { path: '/produtos', label: 'Produtos', icon: 'category' },
  { path: '/clientes', label: 'Clientes', icon: 'group' },
  { path: '/configuracoes', label: 'Configurações', icon: 'settings' },
];

const CATALOG_ACTIVE_PREFIXES = ['/catalogo', '/estoque'] as const;
const WORK_ORDER_ACTIVE_PREFIXES = ['/ordens-servico', '/pedidos', '/work-orders'] as const;

function matchesAnyPrefix(pathname: string, prefixes: readonly string[]): boolean {
  return prefixes.some((prefix) => pathname.startsWith(prefix));
}

function isItemActive(pathname: string, itemPath: string, isNavLinkActive: boolean): boolean {
  if (isNavLinkActive) {
    return true;
  }
  if (itemPath === '/catalogo') {
    return pathname === '/' || matchesAnyPrefix(pathname, CATALOG_ACTIVE_PREFIXES);
  }
  if (itemPath === '/ordens-servico') {
    return matchesAnyPrefix(pathname, WORK_ORDER_ACTIVE_PREFIXES);
  }
  if (itemPath === '/vendas/avulsa') {
    return pathname.startsWith('/vendas');
  }
  return pathname.startsWith(itemPath);
}

function handleBackdropKeyDown(event: KeyboardEvent<HTMLButtonElement>, onClose: () => void): void {
  if (event.key === 'Enter' || event.key === ' ') {
    onClose();
  }
}

function buildNavLinkClassName(active: boolean, isCollapsed: boolean): string {
  const spacingClass = isCollapsed ? 'justify-center px-1' : 'gap-sm px-sm';
  const stateClass = active
    ? 'bg-primary text-on-primary shadow-xs font-semibold'
    : 'text-on-surface-variant hover:bg-surface-container-high hover:text-on-surface';
  return `flex items-center ${spacingClass} py-sm rounded-md transition-all duration-200 ease-in-out font-medium text-xs sm:text-body-sm ${stateClass}`;
}

function buildBadgeClassName(active: boolean): string {
  const colorClass = active
    ? 'bg-blue-500 text-white'
    : 'bg-primary/10 text-primary dark:bg-primary/20 dark:text-primary';
  return `ml-auto font-data-mono text-[9px] font-bold px-1.5 py-0.5 rounded shrink-0 ${colorClass}`;
}

interface CollapseToggleButtonProps {
  readonly isCollapsed: boolean;
  readonly onToggleCollapse: () => void;
}

function CollapseToggleButton({
  isCollapsed,
  onToggleCollapse,
}: Readonly<CollapseToggleButtonProps>) {
  const toggleLabel = isCollapsed ? 'Expandir barra lateral' : 'Recolher barra lateral';
  const toggleIcon = isCollapsed ? 'chevron_right' : 'chevron_left';

  return (
    <button
      type="button"
      data-testid="btn-toggle-sidebar"
      onClick={onToggleCollapse}
      title={toggleLabel}
      aria-label={toggleLabel}
      className="hidden lg:flex p-1.5 text-on-surface-variant hover:text-on-surface hover:bg-surface-container-high rounded-md transition-colors cursor-pointer"
    >
      <span className="material-symbols-outlined text-[18px]">{toggleIcon}</span>
    </button>
  );
}

interface SidebarHeaderProps {
  readonly isCollapsed: boolean;
  readonly onClose: () => void;
  readonly onToggleCollapse?: () => void;
}

function SidebarHeader({
  isCollapsed,
  onClose,
  onToggleCollapse,
}: Readonly<SidebarHeaderProps>) {
  const headerLayoutClass = isCollapsed ? 'justify-center flex-col gap-2' : 'justify-between';

  return (
    <div className={`flex items-center ${headerLayoutClass} px-xs mb-sm`}>
      {!isCollapsed ? (
        <div>
          <h1 className="font-headline text-headline-md font-bold text-on-surface leading-tight tracking-tight">
            Gestão de Esquadrias
          </h1>
          <p className="font-body text-xs text-on-surface-variant font-normal">
            Gestão de Vidros e Alumínio
          </p>
        </div>
      ) : (
        <div
          className="hidden lg:flex items-center justify-center w-8 h-8 rounded-lg bg-primary/10 text-primary font-bold text-sm"
          title="Gestão de Esquadrias"
        >
          GE
        </div>
      )}

      <div className="flex items-center gap-1">
        {onToggleCollapse && (
          <CollapseToggleButton
            isCollapsed={isCollapsed}
            onToggleCollapse={onToggleCollapse}
          />
        )}
        <button
          type="button"
          onClick={onClose}
          className="lg:hidden p-xs text-on-surface-variant hover:bg-surface-container-high rounded-full"
        >
          <span className="material-symbols-outlined text-[20px]">close</span>
        </button>
      </div>
    </div>
  );
}

interface SidebarNavItemProps {
  readonly item: NavItem;
  readonly pathname: string;
  readonly isCollapsed: boolean;
  readonly onClose: () => void;
}

function SidebarNavItem({
  item,
  pathname,
  isCollapsed,
  onClose,
}: Readonly<SidebarNavItemProps>) {
  return (
    <NavLink
      to={item.path}
      onClick={onClose}
      title={isCollapsed ? item.label : undefined}
      className={({ isActive }) =>
        buildNavLinkClassName(isItemActive(pathname, item.path, isActive), isCollapsed)
      }
    >
      {({ isActive }) => {
        const active = isItemActive(pathname, item.path, isActive);
        return (
          <>
            <span className="material-symbols-outlined text-[20px] shrink-0">{item.icon}</span>
            {!isCollapsed && (
              <>
                <span className="font-body truncate">{item.label}</span>
                {item.badge && (
                  <span
                    data-testid="sidebar-unified-badge"
                    className={buildBadgeClassName(active)}
                  >
                    {item.badge}
                  </span>
                )}
              </>
            )}
          </>
        );
      }}
    </NavLink>
  );
}

interface SidebarProps {
  readonly isOpen: boolean;
  readonly onClose: () => void;
  readonly isCollapsed?: boolean;
  readonly onToggleCollapse?: () => void;
}

export function Sidebar({
  isOpen,
  onClose,
  isCollapsed = false,
  onToggleCollapse,
}: Readonly<SidebarProps>) {
  const location = useLocation();
  const navigate = useNavigate();
  const auth = useOptionalAuth();

  const handleLogout = () => {
    auth?.logout();
    onClose();
    navigate('/login', { replace: true });
  };

  const widthClass = isCollapsed ? 'lg:w-16 lg:px-2' : 'lg:w-64';
  const translateClass = isOpen ? 'translate-x-0' : '-translate-x-full lg:translate-x-0';
  const logoutSpacingClass = isCollapsed ? 'justify-center px-1' : 'gap-sm px-sm';

  return (
    <>
      {isOpen && (
        <button
          type="button"
          onClick={onClose}
          onKeyDown={(e) => handleBackdropKeyDown(e, onClose)}
          aria-label="Fechar menu"
          className="lg:hidden fixed inset-0 bg-black/60 z-30 backdrop-blur-sm transition-opacity w-full h-full cursor-default"
        />
      )}

      <aside
        className={`fixed lg:static top-0 left-0 h-screen p-md gap-sm bg-surface-container-lowest border-r border-outline-variant z-40 shrink-0 flex flex-col transition-all duration-300 ease-in-out shadow-xs ${widthClass} w-64 ${translateClass}`}
      >
        <SidebarHeader
          isCollapsed={isCollapsed}
          onClose={onClose}
          onToggleCollapse={onToggleCollapse}
        />

        <nav className="flex-1 flex flex-col gap-xs overflow-y-auto overflow-x-hidden">
          {navItems.map((item) => (
            <SidebarNavItem
              key={item.path}
              item={item}
              pathname={location.pathname}
              isCollapsed={isCollapsed}
              onClose={onClose}
            />
          ))}
        </nav>

        <div className="mt-auto flex flex-col gap-xs border-t border-outline-variant pt-sm">
          <button
            type="button"
            data-testid="btn-logout"
            aria-label="Sair"
            onClick={handleLogout}
            title={isCollapsed ? 'Sair' : undefined}
            className={`flex items-center ${logoutSpacingClass} py-xs text-on-surface-variant hover:text-on-surface hover:bg-surface-container-high rounded-md transition-colors text-xs cursor-pointer`}
          >
            <span aria-hidden="true" className="material-symbols-outlined text-[18px] shrink-0">
              logout
            </span>
            {!isCollapsed && <span className="font-body">Sair</span>}
          </button>
        </div>
      </aside>
    </>
  );
}
