# Architecture

## Why multiple services?

Each business capability owns its code and database.

- User Service -> userdb
- Product Service -> productdb
- Order Service -> orderdb

No service directly reads another service's database.

## Communication

Order Service needs user/product information.

It calls:
- User Service using OpenFeign
- Product Service using OpenFeign

This demonstrates synchronous service-to-service communication.

## Security

JWT is issued after successful authentication.

The gateway validates the token before forwarding protected requests.

Public:
- POST /api/auth/register
- POST /api/auth/login

Protected:
- GET /api/users/**
- POST /api/products/**
- POST /api/orders/**

## Production concepts we will add

- password hashing with BCrypt
- JWT expiration
- role-based authorization
- correlation/request IDs
- actuator
- structured logging
- timeouts
- error response contract
- Docker
- environment-based configuration
