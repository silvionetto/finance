INSERT INTO company_ticker_catalog (company_name, ticker_symbol, exchange)
VALUES ('Cemig (Companhia Energética de Minas Gerais S.A.)', 'CMIG4', 'B3')
ON CONFLICT (ticker_symbol) DO NOTHING;
