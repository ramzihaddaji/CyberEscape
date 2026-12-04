import { Routes } from '@angular/router';
import { Game } from './pages/game/game';
import { Home } from './pages/home/home';
import { NotFound } from './pages/not-found/not-found';
import { Result } from './pages/result/result';

export const routes: Routes = [
  { path: '', component: Home },
  { path: 'game', component: Game },
  { path: 'game/:sessionCode', component: Game },
  { path: 'result', component: Result },
  { path: 'result/:sessionCode', component: Result },
  { path: '**', component: NotFound },
];
