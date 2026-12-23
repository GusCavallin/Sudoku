import { useEffect, useRef } from 'react';

const COLORS = ['#f94144', '#f8961e', '#f9c74f', '#90be6d', '#43aa8b', '#4d96ff', '#9b5de5', '#f15bb5'];
/** How long new pieces keep coming, and how long it all lasts at most (ms). */
const BURST = 1200;
const LONGEST = 6000;

interface Piece {
  x: number;
  y: number;
  vx: number;
  vy: number;
  w: number;
  h: number;
  color: string;
  angle: number;
  spin: number;
  /** Turning over as it falls: the piece narrows and widens. */
  flip: number;
  flipSpeed: number;
  sway: number;
}

function piece(width: number): Piece {
  return {
    x: Math.random() * width,
    y: -20 - Math.random() * 60,
    vx: (Math.random() - 0.5) * 2,
    vy: 1.5 + Math.random() * 2.5,
    w: 7 + Math.random() * 6,
    h: 4 + Math.random() * 5,
    color: COLORS[Math.floor(Math.random() * COLORS.length)],
    angle: Math.random() * Math.PI * 2,
    spin: (Math.random() - 0.5) * 0.2,
    flip: Math.random() * Math.PI * 2,
    flipSpeed: 0.05 + Math.random() * 0.1,
    sway: Math.random() * Math.PI * 2,
  };
}

/**
 * Confetti falling over the whole page, each time `fire` goes up (0 is none). No sound; it
 * lets clicks through, and people who ask for less motion are spared it. It is a popover, to
 * fall in front of a dialog that is already open.
 */
export function Confetti({ fire }: { fire: number }) {
  const canvas = useRef<HTMLCanvasElement>(null);

  useEffect(() => {
    const element = canvas.current;
    const context = element?.getContext('2d');
    if (fire === 0 || !element || !context) return;
    if (window.matchMedia?.('(prefers-reduced-motion: reduce)').matches) return;

    const ratio = window.devicePixelRatio || 1;
    let width = 0;
    let height = 0;
    const resize = () => {
      width = window.innerWidth;
      height = window.innerHeight;
      element.width = width * ratio;
      element.height = height * ratio;
      context.setTransform(ratio, 0, 0, ratio, 0, 0);
    };
    resize();
    window.addEventListener('resize', resize);
    element.hidden = false;
    element.showPopover?.();

    // About as many pieces as the screen is wide, coming in over the first second or so.
    const total = Math.min(260, Math.max(120, Math.round(width / 5)));
    const pieces: Piece[] = [];
    const start = performance.now();
    let frame = 0;
    let last = start;

    const draw = (now: number) => {
      const elapsed = now - start;
      const step = Math.min(3, (now - last) / 16.7); // in 60 fps frames, steady on any screen
      last = now;
      const due = elapsed < BURST ? Math.round((total * elapsed) / BURST) : total;
      while (pieces.length < due) pieces.push(piece(width));

      context.clearRect(0, 0, width, height);
      let falling = 0;
      for (const p of pieces) {
        p.vy = Math.min(p.vy + 0.05 * step, 4.5); // gravity, then the air holds it back
        p.sway += 0.03 * step;
        p.x += (p.vx + Math.sin(p.sway) * 0.8) * step;
        p.y += p.vy * step;
        p.angle += p.spin * step;
        p.flip += p.flipSpeed * step;
        if (p.y > height + 20) continue;
        falling++;
        context.save();
        context.translate(p.x, p.y);
        context.rotate(p.angle);
        context.scale(1, Math.cos(p.flip));
        context.fillStyle = p.color;
        context.fillRect(-p.w / 2, -p.h / 2, p.w, p.h);
        context.restore();
      }
      if ((falling > 0 || pieces.length < total) && elapsed < LONGEST) {
        frame = requestAnimationFrame(draw);
      } else {
        stop();
      }
    };

    const stop = () => {
      cancelAnimationFrame(frame);
      window.removeEventListener('resize', resize);
      context.clearRect(0, 0, width, height);
      element.hidePopover?.();
      element.hidden = true;
    };
    frame = requestAnimationFrame(draw);
    return stop;
  }, [fire]);

  return <canvas ref={canvas} className="confetti" aria-hidden="true" popover="manual" hidden />;
}
