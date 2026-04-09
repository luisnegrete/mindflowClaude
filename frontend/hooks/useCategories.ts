import { useQuery } from '@tanstack/react-query';
import { apiClient } from '@/lib/axios';
import { CategoryResponse } from '@/lib/types';

export const CATEGORIES_QUERY_KEY = ['categories'];

export function useCategories() {
  return useQuery<CategoryResponse[]>({
    queryKey: CATEGORIES_QUERY_KEY,
    queryFn: async () => {
      const { data } = await apiClient.get<CategoryResponse[]>('/categories');
      return data;
    },
    staleTime: Infinity, // las categorías del sistema no cambian
  });
}