





-- Name: categories; Type: TABLE; Schema: public; Owner: -

CREATE TABLE public.categories (
    id bigint NOT NULL,
    created_at timestamp with time zone,
    updated_at timestamp with time zone,
    deleted_at timestamp with time zone,
    user_id bigint,
    name character varying(255) NOT NULL,
    type character varying(50) NOT NULL,
    idempotency_key character varying(64)
);


-- Name: categories_id_seq; Type: SEQUENCE; Schema: public; Owner: -

CREATE SEQUENCE public.categories_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


-- Name: categories_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -

ALTER SEQUENCE public.categories_id_seq OWNED BY public.categories.id;


-- Name: fx_rates; Type: TABLE; Schema: public; Owner: -

CREATE TABLE public.fx_rates (
    id bigint NOT NULL,
    created_at timestamp with time zone,
    updated_at timestamp with time zone,
    deleted_at timestamp with time zone,
    base character varying(3) NOT NULL,
    date date NOT NULL,
    rate bigint NOT NULL
);


-- Name: fx_rates_id_seq; Type: SEQUENCE; Schema: public; Owner: -

CREATE SEQUENCE public.fx_rates_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


-- Name: fx_rates_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -

ALTER SEQUENCE public.fx_rates_id_seq OWNED BY public.fx_rates.id;


-- Name: gold_prices; Type: TABLE; Schema: public; Owner: -

CREATE TABLE public.gold_prices (
    id bigint NOT NULL,
    created_at timestamp with time zone,
    updated_at timestamp with time zone,
    deleted_at timestamp with time zone,
    symbol character varying(8) DEFAULT 'XAU'::character varying NOT NULL,
    currency character varying(3) DEFAULT 'USD'::character varying NOT NULL,
    currency_symbol character varying(8) DEFAULT '$'::character varying NOT NULL,
    exchange_rate numeric(18,6) DEFAULT 1 NOT NULL,
    price_per_ounce_usd numeric(18,6) NOT NULL,
    source_updated_at timestamp with time zone NOT NULL,
    source_readable_age character varying(64) DEFAULT ''::character varying NOT NULL
);


-- Name: gold_prices_id_seq; Type: SEQUENCE; Schema: public; Owner: -

CREATE SEQUENCE public.gold_prices_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


-- Name: gold_prices_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -

ALTER SEQUENCE public.gold_prices_id_seq OWNED BY public.gold_prices.id;


-- Name: gold_tax_preferences; Type: TABLE; Schema: public; Owner: -

CREATE TABLE public.gold_tax_preferences (
    id bigint NOT NULL,
    created_at timestamp with time zone,
    updated_at timestamp with time zone,
    deleted_at timestamp with time zone,
    user_id bigint NOT NULL,
    carat numeric(5,2) NOT NULL,
    tax_rate numeric(5,2) NOT NULL,
    idempotency_key character varying(64)
);


-- Name: gold_tax_preferences_id_seq; Type: SEQUENCE; Schema: public; Owner: -

CREATE SEQUENCE public.gold_tax_preferences_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


-- Name: gold_tax_preferences_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -

ALTER SEQUENCE public.gold_tax_preferences_id_seq OWNED BY public.gold_tax_preferences.id;


-- Name: golds; Type: TABLE; Schema: public; Owner: -

CREATE TABLE public.golds (
    id bigint NOT NULL,
    created_at timestamp with time zone,
    updated_at timestamp with time zone,
    deleted_at timestamp with time zone,
    wallet_id bigint NOT NULL,
    date timestamp with time zone NOT NULL,
    grams numeric NOT NULL,
    price numeric NOT NULL,
    type character varying(100) NOT NULL,
    carat numeric(5,2),
    notes text,
    idempotency_key character varying(64)
);


-- Name: golds_id_seq; Type: SEQUENCE; Schema: public; Owner: -

CREATE SEQUENCE public.golds_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


-- Name: golds_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -

ALTER SEQUENCE public.golds_id_seq OWNED BY public.golds.id;


-- Name: releases; Type: TABLE; Schema: public; Owner: -

CREATE TABLE public.releases (
    id bigint NOT NULL,
    created_at timestamp with time zone,
    updated_at timestamp with time zone,
    deleted_at timestamp with time zone,
    url text NOT NULL,
    version_code bigint NOT NULL
);


-- Name: releases_id_seq; Type: SEQUENCE; Schema: public; Owner: -

CREATE SEQUENCE public.releases_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


-- Name: releases_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -

ALTER SEQUENCE public.releases_id_seq OWNED BY public.releases.id;


-- Name: sessions; Type: TABLE; Schema: public; Owner: -

CREATE TABLE public.sessions (
    id bigint NOT NULL,
    created_at timestamp with time zone,
    updated_at timestamp with time zone,
    deleted_at timestamp with time zone,
    user_id bigint NOT NULL,
    token text NOT NULL
);


-- Name: sessions_id_seq; Type: SEQUENCE; Schema: public; Owner: -

CREATE SEQUENCE public.sessions_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


-- Name: sessions_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -

ALTER SEQUENCE public.sessions_id_seq OWNED BY public.sessions.id;


-- Name: transactions; Type: TABLE; Schema: public; Owner: -

CREATE TABLE public.transactions (
    id bigint NOT NULL,
    created_at timestamp with time zone,
    updated_at timestamp with time zone,
    deleted_at timestamp with time zone,
    wallet_id bigint,
    category_id bigint,
    amount numeric,
    description text,
    date timestamp with time zone,
    idempotency_key character varying(64)
);


-- Name: transactions_id_seq; Type: SEQUENCE; Schema: public; Owner: -

CREATE SEQUENCE public.transactions_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


-- Name: transactions_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -

ALTER SEQUENCE public.transactions_id_seq OWNED BY public.transactions.id;


-- Name: users; Type: TABLE; Schema: public; Owner: -

CREATE TABLE public.users (
    id bigint NOT NULL,
    created_at timestamp with time zone,
    updated_at timestamp with time zone,
    deleted_at timestamp with time zone,
    email character varying(255) NOT NULL,
    name character varying(255) NOT NULL,
    password character varying(255) NOT NULL
);


-- Name: users_id_seq; Type: SEQUENCE; Schema: public; Owner: -

CREATE SEQUENCE public.users_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


-- Name: users_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -

ALTER SEQUENCE public.users_id_seq OWNED BY public.users.id;


-- Name: wallets; Type: TABLE; Schema: public; Owner: -

CREATE TABLE public.wallets (
    id bigint NOT NULL,
    created_at timestamp with time zone,
    updated_at timestamp with time zone,
    deleted_at timestamp with time zone,
    user_id bigint NOT NULL,
    name character varying(255) NOT NULL,
    type character varying(50) NOT NULL,
    idempotency_key character varying(64)
);


-- Name: wallets_id_seq; Type: SEQUENCE; Schema: public; Owner: -

CREATE SEQUENCE public.wallets_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


-- Name: wallets_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -

ALTER SEQUENCE public.wallets_id_seq OWNED BY public.wallets.id;


-- Name: categories id; Type: DEFAULT; Schema: public; Owner: -

ALTER TABLE ONLY public.categories ALTER COLUMN id SET DEFAULT nextval('public.categories_id_seq'::regclass);


-- Name: fx_rates id; Type: DEFAULT; Schema: public; Owner: -

ALTER TABLE ONLY public.fx_rates ALTER COLUMN id SET DEFAULT nextval('public.fx_rates_id_seq'::regclass);


-- Name: gold_prices id; Type: DEFAULT; Schema: public; Owner: -

ALTER TABLE ONLY public.gold_prices ALTER COLUMN id SET DEFAULT nextval('public.gold_prices_id_seq'::regclass);


-- Name: gold_tax_preferences id; Type: DEFAULT; Schema: public; Owner: -

ALTER TABLE ONLY public.gold_tax_preferences ALTER COLUMN id SET DEFAULT nextval('public.gold_tax_preferences_id_seq'::regclass);


-- Name: golds id; Type: DEFAULT; Schema: public; Owner: -

ALTER TABLE ONLY public.golds ALTER COLUMN id SET DEFAULT nextval('public.golds_id_seq'::regclass);


-- Name: releases id; Type: DEFAULT; Schema: public; Owner: -

ALTER TABLE ONLY public.releases ALTER COLUMN id SET DEFAULT nextval('public.releases_id_seq'::regclass);


-- Name: sessions id; Type: DEFAULT; Schema: public; Owner: -

ALTER TABLE ONLY public.sessions ALTER COLUMN id SET DEFAULT nextval('public.sessions_id_seq'::regclass);


-- Name: transactions id; Type: DEFAULT; Schema: public; Owner: -

ALTER TABLE ONLY public.transactions ALTER COLUMN id SET DEFAULT nextval('public.transactions_id_seq'::regclass);


-- Name: users id; Type: DEFAULT; Schema: public; Owner: -

ALTER TABLE ONLY public.users ALTER COLUMN id SET DEFAULT nextval('public.users_id_seq'::regclass);


-- Name: wallets id; Type: DEFAULT; Schema: public; Owner: -

ALTER TABLE ONLY public.wallets ALTER COLUMN id SET DEFAULT nextval('public.wallets_id_seq'::regclass);


-- Name: categories categories_pkey; Type: CONSTRAINT; Schema: public; Owner: -

ALTER TABLE ONLY public.categories
    ADD CONSTRAINT categories_pkey PRIMARY KEY (id);


-- Name: fx_rates fx_rates_pkey; Type: CONSTRAINT; Schema: public; Owner: -

ALTER TABLE ONLY public.fx_rates
    ADD CONSTRAINT fx_rates_pkey PRIMARY KEY (id);


-- Name: gold_prices gold_prices_pkey; Type: CONSTRAINT; Schema: public; Owner: -

ALTER TABLE ONLY public.gold_prices
    ADD CONSTRAINT gold_prices_pkey PRIMARY KEY (id);


-- Name: gold_tax_preferences gold_tax_preferences_pkey; Type: CONSTRAINT; Schema: public; Owner: -

ALTER TABLE ONLY public.gold_tax_preferences
    ADD CONSTRAINT gold_tax_preferences_pkey PRIMARY KEY (id);


-- Name: golds golds_pkey; Type: CONSTRAINT; Schema: public; Owner: -

ALTER TABLE ONLY public.golds
    ADD CONSTRAINT golds_pkey PRIMARY KEY (id);


-- Name: releases releases_pkey; Type: CONSTRAINT; Schema: public; Owner: -

ALTER TABLE ONLY public.releases
    ADD CONSTRAINT releases_pkey PRIMARY KEY (id);


-- Name: sessions sessions_pkey; Type: CONSTRAINT; Schema: public; Owner: -

ALTER TABLE ONLY public.sessions
    ADD CONSTRAINT sessions_pkey PRIMARY KEY (id);


-- Name: transactions transactions_pkey; Type: CONSTRAINT; Schema: public; Owner: -

ALTER TABLE ONLY public.transactions
    ADD CONSTRAINT transactions_pkey PRIMARY KEY (id);


-- Name: users users_pkey; Type: CONSTRAINT; Schema: public; Owner: -

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_pkey PRIMARY KEY (id);


-- Name: wallets wallets_pkey; Type: CONSTRAINT; Schema: public; Owner: -

ALTER TABLE ONLY public.wallets
    ADD CONSTRAINT wallets_pkey PRIMARY KEY (id);


-- Name: idx_categories_deleted_at; Type: INDEX; Schema: public; Owner: -

CREATE INDEX idx_categories_deleted_at ON public.categories USING btree (deleted_at);


-- Name: idx_categories_idempotency_key; Type: INDEX; Schema: public; Owner: -

CREATE UNIQUE INDEX idx_categories_idempotency_key ON public.categories USING btree (idempotency_key);


-- Name: idx_categories_user_id; Type: INDEX; Schema: public; Owner: -

CREATE INDEX idx_categories_user_id ON public.categories USING btree (user_id);


-- Name: idx_fx_rates_base; Type: INDEX; Schema: public; Owner: -

CREATE INDEX idx_fx_rates_base ON public.fx_rates USING btree (base);


-- Name: idx_fx_rates_date; Type: INDEX; Schema: public; Owner: -

CREATE INDEX idx_fx_rates_date ON public.fx_rates USING btree (date);


-- Name: idx_fx_rates_deleted_at; Type: INDEX; Schema: public; Owner: -

CREATE INDEX idx_fx_rates_deleted_at ON public.fx_rates USING btree (deleted_at);


-- Name: idx_gold_prices_deleted_at; Type: INDEX; Schema: public; Owner: -

CREATE INDEX idx_gold_prices_deleted_at ON public.gold_prices USING btree (deleted_at);


-- Name: idx_gold_prices_source_updated_at; Type: INDEX; Schema: public; Owner: -

CREATE INDEX idx_gold_prices_source_updated_at ON public.gold_prices USING btree (source_updated_at);


-- Name: idx_gold_tax_preferences_deleted_at; Type: INDEX; Schema: public; Owner: -

CREATE INDEX idx_gold_tax_preferences_deleted_at ON public.gold_tax_preferences USING btree (deleted_at);


-- Name: idx_gold_tax_preferences_idempotency_key; Type: INDEX; Schema: public; Owner: -

CREATE UNIQUE INDEX idx_gold_tax_preferences_idempotency_key ON public.gold_tax_preferences USING btree (idempotency_key);


-- Name: idx_gold_tax_preferences_user_carat; Type: INDEX; Schema: public; Owner: -

CREATE UNIQUE INDEX idx_gold_tax_preferences_user_carat ON public.gold_tax_preferences USING btree (user_id, carat);


-- Name: idx_golds_date; Type: INDEX; Schema: public; Owner: -

CREATE INDEX idx_golds_date ON public.golds USING btree (date);


-- Name: idx_golds_deleted_at; Type: INDEX; Schema: public; Owner: -

CREATE INDEX idx_golds_deleted_at ON public.golds USING btree (deleted_at);


-- Name: idx_golds_idempotency_key; Type: INDEX; Schema: public; Owner: -

CREATE UNIQUE INDEX idx_golds_idempotency_key ON public.golds USING btree (idempotency_key);


-- Name: idx_golds_wallet_id; Type: INDEX; Schema: public; Owner: -

CREATE INDEX idx_golds_wallet_id ON public.golds USING btree (wallet_id);


-- Name: idx_releases_deleted_at; Type: INDEX; Schema: public; Owner: -

CREATE INDEX idx_releases_deleted_at ON public.releases USING btree (deleted_at);


-- Name: idx_releases_version_code; Type: INDEX; Schema: public; Owner: -

CREATE INDEX idx_releases_version_code ON public.releases USING btree (version_code);


-- Name: idx_sessions_deleted_at; Type: INDEX; Schema: public; Owner: -

CREATE INDEX idx_sessions_deleted_at ON public.sessions USING btree (deleted_at);


-- Name: idx_sessions_token; Type: INDEX; Schema: public; Owner: -

CREATE UNIQUE INDEX idx_sessions_token ON public.sessions USING btree (token);


-- Name: idx_sessions_user_id; Type: INDEX; Schema: public; Owner: -

CREATE INDEX idx_sessions_user_id ON public.sessions USING btree (user_id);


-- Name: idx_transactions_deleted_at; Type: INDEX; Schema: public; Owner: -

CREATE INDEX idx_transactions_deleted_at ON public.transactions USING btree (deleted_at);


-- Name: idx_transactions_idempotency_key; Type: INDEX; Schema: public; Owner: -

CREATE UNIQUE INDEX idx_transactions_idempotency_key ON public.transactions USING btree (idempotency_key);


-- Name: idx_users_deleted_at; Type: INDEX; Schema: public; Owner: -

CREATE INDEX idx_users_deleted_at ON public.users USING btree (deleted_at);


-- Name: idx_users_email; Type: INDEX; Schema: public; Owner: -

CREATE UNIQUE INDEX idx_users_email ON public.users USING btree (email);


-- Name: idx_wallets_deleted_at; Type: INDEX; Schema: public; Owner: -

CREATE INDEX idx_wallets_deleted_at ON public.wallets USING btree (deleted_at);


-- Name: idx_wallets_idempotency_key; Type: INDEX; Schema: public; Owner: -

CREATE UNIQUE INDEX idx_wallets_idempotency_key ON public.wallets USING btree (idempotency_key);


-- Name: idx_wallets_type; Type: INDEX; Schema: public; Owner: -

CREATE INDEX idx_wallets_type ON public.wallets USING btree (type);


-- Name: idx_wallets_user_id; Type: INDEX; Schema: public; Owner: -

CREATE INDEX idx_wallets_user_id ON public.wallets USING btree (user_id);


-- Name: transactions fk_categories_transactions; Type: FK CONSTRAINT; Schema: public; Owner: -

ALTER TABLE ONLY public.transactions
    ADD CONSTRAINT fk_categories_transactions FOREIGN KEY (category_id) REFERENCES public.categories(id);


-- Name: categories fk_users_categories; Type: FK CONSTRAINT; Schema: public; Owner: -

ALTER TABLE ONLY public.categories
    ADD CONSTRAINT fk_users_categories FOREIGN KEY (user_id) REFERENCES public.users(id) ON DELETE CASCADE;


-- Name: sessions fk_users_sessions; Type: FK CONSTRAINT; Schema: public; Owner: -

ALTER TABLE ONLY public.sessions
    ADD CONSTRAINT fk_users_sessions FOREIGN KEY (user_id) REFERENCES public.users(id) ON DELETE CASCADE;


-- Name: wallets fk_users_wallets; Type: FK CONSTRAINT; Schema: public; Owner: -

ALTER TABLE ONLY public.wallets
    ADD CONSTRAINT fk_users_wallets FOREIGN KEY (user_id) REFERENCES public.users(id) ON DELETE CASCADE;


-- Name: golds fk_wallets_golds; Type: FK CONSTRAINT; Schema: public; Owner: -

ALTER TABLE ONLY public.golds
    ADD CONSTRAINT fk_wallets_golds FOREIGN KEY (wallet_id) REFERENCES public.wallets(id) ON DELETE CASCADE;


-- Name: transactions fk_wallets_transactions; Type: FK CONSTRAINT; Schema: public; Owner: -

ALTER TABLE ONLY public.transactions
    ADD CONSTRAINT fk_wallets_transactions FOREIGN KEY (wallet_id) REFERENCES public.wallets(id) ON DELETE CASCADE;




