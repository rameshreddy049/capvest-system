import React from 'react';
import { Card, CardContent } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { TrendingUp, TrendingDown, Minus, LucideIcon } from 'lucide-react';
import { cn } from '@/lib/utils';

interface KPICardProps {
  title: string;
  value: string | number;
  trend?: 'up' | 'down' | 'neutral';
  trendValue?: string;
  icon?: LucideIcon;
  color?: string;
  className?: string;
  isLoading?: boolean;
}

export const KPICard: React.FC<KPICardProps> = ({
  title,
  value,
  trend,
  trendValue,
  icon: Icon,
  color = 'capvest-blue',
  className,
  isLoading = false,
}) => {
  const getTrendIcon = () => {
    switch (trend) {
      case 'up':
        return <TrendingUp className="h-3 w-3" />;
      case 'down':
        return <TrendingDown className="h-3 w-3" />;
      default:
        return <Minus className="h-3 w-3" />;
    }
  };

  const getTrendColor = () => {
    switch (trend) {
      case 'up':
        return 'text-status-approved bg-green-50';
      case 'down':
        return 'text-status-rejected bg-red-50';
      default:
        return 'text-capvest-gray bg-gray-50';
    }
  };

  if (isLoading) {
    return (
      <Card className={cn('hover:shadow-md transition-shadow', className)}>
        <CardContent className="p-6">
          <div className="animate-pulse">
            <div className="flex items-center justify-between mb-4">
              <div className="h-4 bg-gray-200 rounded w-24"></div>
              <div className="h-8 w-8 bg-gray-200 rounded"></div>
            </div>
            <div className="h-8 bg-gray-200 rounded w-20 mb-2"></div>
            <div className="h-4 bg-gray-200 rounded w-16"></div>
          </div>
        </CardContent>
      </Card>
    );
  }

  return (
    <Card className={cn('hover:shadow-md transition-shadow', className)}>
      <CardContent className="p-6">
        <div className="flex items-center justify-between mb-4">
          <h3 className="text-sm font-medium text-capvest-gray">{title}</h3>
          {Icon && (
            <div className={cn(
              'p-2 rounded-lg',
              color === 'capvest-blue' && 'bg-capvest-blue-light text-capvest-blue',
              color === 'capvest-green' && 'bg-green-50 text-capvest-green',
              color === 'status-pending' && 'bg-yellow-50 text-status-pending',
              color === 'status-rejected' && 'bg-red-50 text-status-rejected'
            )}>
              <Icon className="h-4 w-4" />
            </div>
          )}
        </div>
        
        <div className="flex items-end justify-between">
          <div>
            <p className="text-2xl font-bold text-foreground mb-1">
              {typeof value === 'number' ? value.toLocaleString() : value}
            </p>
            {trendValue && (
              <Badge variant="secondary" className={cn('text-xs', getTrendColor())}>
                {getTrendIcon()}
                <span className="ml-1">{trendValue}</span>
              </Badge>
            )}
          </div>
        </div>
      </CardContent>
    </Card>
  );
};

interface KPIGridProps {
  kpis: Array<{
    id: string;
    title: string;
    value: string | number;
    trend?: 'up' | 'down' | 'neutral';
    trendValue?: string;
    icon?: LucideIcon;
    color?: string;
  }>;
  isLoading?: boolean;
  className?: string;
}

export const KPIGrid: React.FC<KPIGridProps> = ({ 
  kpis, 
  isLoading = false, 
  className 
}) => {
  if (isLoading) {
    return (
      <div className={cn('grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4', className)}>
        {Array.from({ length: 4 }).map((_, index) => (
          <KPICard
            key={index}
            title=""
            value=""
            isLoading={true}
          />
        ))}
      </div>
    );
  }

  return (
    <div className={cn('grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4', className)}>
      {kpis.map((kpi) => (
        <KPICard
          key={kpi.id}
          title={kpi.title}
          value={kpi.value}
          trend={kpi.trend}
          trendValue={kpi.trendValue}
          icon={kpi.icon}
          color={kpi.color}
        />
      ))}
    </div>
  );
};
