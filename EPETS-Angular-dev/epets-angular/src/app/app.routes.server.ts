import { RenderMode, ServerRoute } from '@angular/ssr';
import { adminGuard, visitanteGuard } from './guards/auth.guard';

export const serverRoutes: ServerRoute[] = [{ path: '**', renderMode: RenderMode.Client }];
