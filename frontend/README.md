# Hospital Management frontend

## Run locally

Copy `../.env.example` to `.env.local` and set `VITE_API_BASE_URL` to the API Gateway URL. Do not commit `.env.local` or other real environment files.

Install dependencies and start the development server:

```sh
npm install
npm run dev
```

All frontend requests use the configured API Gateway URL. The default local gateway URL is `http://localhost:4004`.
