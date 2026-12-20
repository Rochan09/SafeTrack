declare module 'chart.js' {
  export type ChartType = string;

  export interface ChartDataset<TType = ChartType, TData = number[]> {
    data: TData;
    backgroundColor?: unknown;
    borderColor?: unknown;
    borderWidth?: number;
    borderRadius?: number;
    borderSkipped?: boolean;
    hoverOffset?: number;
    [key: string]: unknown;
  }

  export interface ChartData<TType = ChartType, TData = number[], TLabel = string> {
    labels?: TLabel[];
    datasets: Array<ChartDataset<TType, TData>>;
  }

  export interface ChartConfiguration<TType = ChartType, TData = number[], TLabel = string> {
    type?: TType;
    data?: ChartData<TType, TData, TLabel>;
    options?: {
      [key: string]: unknown;
    };
    plugins?: unknown[];
  }
}
