/**
 * A small, strict XML reader: enough for the game's board and game files, and nothing more.
 *
 * It reads elements, attributes, text, CDATA, comments, processing instructions and the five
 * predefined entities plus character references. It refuses DOCTYPE declarations, so a crafted
 * file cannot define entities, as the Java reader refuses them.
 */

export interface XmlElement {
  tag: string;
  attributes: Record<string, string>;
  children: XmlElement[];
  /** The element's own text, joined (enough for leaf elements such as <int>7</int>). */
  text: string;
  parent: XmlElement | null;
}

export class XmlError extends Error {}

const NAME = /[A-Za-z_:][-\w.:]*/y;
const ENTITIES: Record<string, string> = { amp: '&', lt: '<', gt: '>', quot: '"', apos: "'" };

export function parseXml(source: string): XmlElement {
  let pos = source.charCodeAt(0) === 0xfeff ? 1 : 0;
  let root: XmlElement | null = null;
  let current: XmlElement | null = null;

  const fail = (message: string): never => {
    const line = source.slice(0, pos).split('\n').length;
    throw new XmlError(`${message} (line ${line})`);
  };

  const readName = (): string => {
    NAME.lastIndex = pos;
    const match = NAME.exec(source);
    if (!match) fail('Expected a name');
    pos = NAME.lastIndex;
    return match![0];
  };

  const skipSpace = () => {
    while (pos < source.length && /\s/.test(source[pos])) pos++;
  };

  const skipPast = (end: string, what: string) => {
    const at = source.indexOf(end, pos);
    if (at < 0) fail(`Unclosed ${what}`);
    pos = at + end.length;
  };

  const decode = (text: string): string =>
    text.replace(/&([^;&]*);|&/g, (whole, entity: string | undefined) => {
      if (entity === undefined) return fail('A bare "&" must be written as &amp;');
      if (entity in ENTITIES) return ENTITIES[entity];
      const code = /^#x[0-9a-f]+$/i.test(entity) ? parseInt(entity.slice(2), 16)
        : /^#\d+$/.test(entity) ? parseInt(entity.slice(1), 10) : NaN;
      if (Number.isNaN(code) || code > 0x10ffff) return fail(`Unknown entity ${whole}`);
      return String.fromCodePoint(code);
    });

  while (pos < source.length) {
    if (source[pos] !== '<') {
      const end = source.indexOf('<', pos);
      const raw = source.slice(pos, end < 0 ? source.length : end);
      if (current) current.text += decode(raw);
      else if (raw.trim()) fail('Text outside the root element');
      pos += raw.length;
      continue;
    }

    if (source.startsWith('<!--', pos)) {
      pos += 4;
      skipPast('-->', 'comment');
    } else if (source.startsWith('<![CDATA[', pos)) {
      if (!current) fail('CDATA outside the root element');
      const start = pos + 9;
      pos = start;
      skipPast(']]>', 'CDATA section');
      current!.text += source.slice(start, pos - 3);
    } else if (source.startsWith('<!', pos)) {
      fail('DOCTYPE and other declarations are not allowed');
    } else if (source.startsWith('<?', pos)) {
      pos += 2;
      skipPast('?>', 'processing instruction');
    } else if (source.startsWith('</', pos)) {
      pos += 2;
      const tag = readName();
      skipSpace();
      if (source[pos] !== '>') fail(`Expected ">" after </${tag}`);
      pos++;
      if (!current || current.tag !== tag) fail(`Unexpected </${tag}>`);
      current = current!.parent;
    } else {
      pos++;
      if (root && !current) fail('More than one root element');
      const element: XmlElement = { tag: readName(), attributes: {}, children: [], text: '', parent: current };
      for (;;) {
        const before = pos;
        skipSpace();
        if (source.startsWith('/>', pos) || source[pos] === '>') break;
        if (pos === before) fail(`Expected a space or ">" in <${element.tag}>`);
        const name = readName();
        skipSpace();
        if (source[pos] !== '=') fail(`Expected "=" after ${name}`);
        pos++;
        skipSpace();
        const quote = source[pos];
        if (quote !== '"' && quote !== "'") fail(`Expected a quoted value for ${name}`);
        const end = source.indexOf(quote, pos + 1);
        if (end < 0) fail(`Unclosed value for ${name}`);
        if (name in element.attributes) fail(`Repeated attribute ${name}`);
        element.attributes[name] = decode(source.slice(pos + 1, end));
        pos = end + 1;
      }
      if (current) current.children.push(element);
      else root = element;
      if (source[pos] === '/') {
        pos += 2;
      } else {
        pos++;
        current = element;
      }
    }
  }

  if (current) fail(`Unclosed <${current.tag}>`);
  if (!root) fail('No root element');
  return root!;
}
