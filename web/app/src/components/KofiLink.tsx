/** The link to support the game, with a heart that beats a few times, and while pointed at. */
export function KofiLink({ children }: { children: string }) {
  return (
    <a className="kofi" href="https://ko-fi.com/gustavocavallin" target="_blank" rel="noopener noreferrer">
      {children}{' '}
      <span className="kofi-name">Ko-fi <span className="heart" aria-hidden="true">❤️</span></span>
    </a>
  );
}
