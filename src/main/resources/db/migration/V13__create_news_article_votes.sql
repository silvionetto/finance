CREATE TABLE news_article_votes (
    user_id BIGINT NOT NULL REFERENCES app_users(id) ON DELETE CASCADE,
    article_url TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_news_article_votes PRIMARY KEY (user_id, article_url)
);

CREATE INDEX idx_news_article_votes_article_url
    ON news_article_votes (article_url);
