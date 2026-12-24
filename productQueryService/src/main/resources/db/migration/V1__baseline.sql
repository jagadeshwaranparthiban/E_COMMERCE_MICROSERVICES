--
-- PostgreSQL database dump
--

-- Dumped from database version 17.2
-- Dumped by pg_dump version 17.2

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET transaction_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: processed_events; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.processed_events (
    event_id character varying(255) NOT NULL,
    processed_at timestamp(6) with time zone
);


ALTER TABLE public.processed_events OWNER TO postgres;

--
-- Name: product_command; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.product_command (
    product_id bigint NOT NULL,
    description character varying(255),
    name character varying(255),
    price numeric(38,2),
    category character varying(255),
    CONSTRAINT product_command_category_check CHECK (((category)::text = ANY ((ARRAY['ELECTRONICS'::character varying, 'CLOTHING'::character varying, 'BOOKS'::character varying, 'HOME_AND_KITCHEN'::character varying, 'GROCERY'::character varying, 'BEAUTY_AND_PERSONAL_CARE'::character varying, 'SPORTS_AND_FITNESS'::character varying, 'TOYS'::character varying, 'AUTOMOTIVE'::character varying, 'STATIONARY'::character varying, 'OTHER'::character varying])::text[])))
);


ALTER TABLE public.product_command OWNER TO postgres;

--
-- Name: product_command_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.product_command_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.product_command_seq OWNER TO postgres;

--
-- Name: product_query; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.product_query (
    product_id bigint NOT NULL,
    description character varying(255),
    name character varying(255),
    price numeric(38,2),
    category character varying(255),
    CONSTRAINT product_query_category_check CHECK (((category)::text = ANY ((ARRAY['ELECTRONICS'::character varying, 'CLOTHING'::character varying, 'BOOKS'::character varying, 'HOME_AND_KITCHEN'::character varying, 'GROCERY'::character varying, 'BEAUTY_AND_PERSONAL_CARE'::character varying, 'SPORTS_AND_FITNESS'::character varying, 'TOYS'::character varying, 'AUTOMOTIVE'::character varying, 'STATIONARY'::character varying, 'OTHER'::character varying])::text[])))
);


ALTER TABLE public.product_query OWNER TO postgres;

--
-- Name: product_query_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.product_query_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.product_query_seq OWNER TO postgres;

--
-- Name: processed_events processed_events_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.processed_events
    ADD CONSTRAINT processed_events_pkey PRIMARY KEY (event_id);


--
-- Name: product_command product_command_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.product_command
    ADD CONSTRAINT product_command_pkey PRIMARY KEY (product_id);


--
-- Name: product_query product_query_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.product_query
    ADD CONSTRAINT product_query_pkey PRIMARY KEY (product_id);


--
-- PostgreSQL database dump complete
--

