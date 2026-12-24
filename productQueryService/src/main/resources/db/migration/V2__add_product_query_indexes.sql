-- Category lookups (findByCategory): already present, keep
CREATE INDEX CONCURRENTLY IF NOT EXISTS idx_product_query_category
    ON public.product_query (category);

-- Case-insensitive name search: only if the code actually uses LOWER(name)
CREATE INDEX CONCURRENTLY IF NOT EXISTS idx_product_query_name_lower
    ON public.product_query (LOWER(name));