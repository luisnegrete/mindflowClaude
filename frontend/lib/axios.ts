import axios from 'axios';
import Cookies from 'js-cookie';

const ACCESS_TOKEN_KEY = 'mindflow_access';
const REFRESH_TOKEN_KEY = 'mindflow_refresh';

export const apiClient = axios.create({
  baseURL: process.env.NEXT_PUBLIC_API_URL,
  headers: { 'Content-Type': 'application/json' },
});

// Attach access token to every request
apiClient.interceptors.request.use((config) => {
  const token = Cookies.get(ACCESS_TOKEN_KEY);
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// Auth endpoints that must never trigger the refresh interceptor
const AUTH_URLS = ['/auth/login', '/auth/register', '/auth/refresh'];

// On 401: try refresh, then retry once; on failure clear session.
// Auth endpoints are excluded — their 401s are legitimate credential errors.
apiClient.interceptors.response.use(
  (response) => response,
  async (error) => {
    const original = error.config;
    const isAuthEndpoint = AUTH_URLS.some((url) => original.url?.includes(url));

    if (error.response?.status === 401 && !original._retry && !isAuthEndpoint) {
      original._retry = true;
      const refreshToken = Cookies.get(REFRESH_TOKEN_KEY);

      if (refreshToken) {
        try {
          const { data } = await axios.post(
            `${process.env.NEXT_PUBLIC_API_URL}/auth/refresh`,
            { refreshToken },
          );
          Cookies.set(ACCESS_TOKEN_KEY, data.accessToken, COOKIE_OPTS);
          original.headers.Authorization = `Bearer ${data.accessToken}`;
          return apiClient(original);
        } catch {
          clearSession();
          window.location.href = '/login';
        }
      } else {
        clearSession();
        window.location.href = '/login';
      }
    }

    return Promise.reject(error);
  },
);

const COOKIE_OPTS: Cookies.CookieAttributes = {
  sameSite: 'strict',
  path: '/',
};

export function saveSession(accessToken: string, refreshToken: string) {
  Cookies.set(ACCESS_TOKEN_KEY, accessToken, COOKIE_OPTS);
  Cookies.set(REFRESH_TOKEN_KEY, refreshToken, COOKIE_OPTS);
}

export function clearSession() {
  Cookies.remove(ACCESS_TOKEN_KEY, COOKIE_OPTS);
  Cookies.remove(REFRESH_TOKEN_KEY, COOKIE_OPTS);
}

export function getAccessToken() {
  return Cookies.get(ACCESS_TOKEN_KEY);
}