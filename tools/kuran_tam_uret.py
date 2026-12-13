"""Kur'an-ı Kerim sayfasının verisini üretir: app/src/main/assets/kuran/*.txt

Kaynaklar (hiçbir metin değiştirilmez, olduğu gibi kopyalanır):
  - Arapça: Tanzil Projesi, Uthmani metin 1.1 (CC BY 3.0, değiştirilemez)
      https://tanzil.net/pub/download/index.php?quranType=uthmani&outType=xml&agree=true
      (XML'de 1. ayetlerin başındaki besmele ayrı "bismillah" alanındadır; ayrı dosyaya yazılır.)
  - Türkçe okunuş: Tanzil "tr.transliteration" (Çeviriyazı, Muhammet Abay)
      https://tanzil.net/trans/?transID=tr.transliteration&type=txt-2
  - Meal: QuranEnc.com "turkish_rwwad" (Rowwad Tercüme Merkezi), API
      https://quranenc.com/api/v1/translation/sura/turkish_rwwad/{1..114}
  - Sure adları (Türkçe): api.quran.com/api/v4/chapters?language=tr (translated_name)

Kullanım: python3 tools/kuran_tam_uret.py <indirilen-dosyalar-klasörü>
  klasörde: ar.xml, tl.txt, rw/1.json..rw/114.json, chapters_tr.json
"""
import json, os, re, sys
import xml.etree.ElementTree as ET

src = sys.argv[1]
out = os.path.join(os.path.dirname(__file__), '..', 'app', 'src', 'main', 'assets', 'kuran')
os.makedirs(out, exist_ok=True)


def tanzil(path):
    rows, header = [], []
    for line in open(path, encoding='utf-8'):
        line = line.rstrip('\n')
        if line.startswith('#') or not line:
            if line.startswith('#'):
                header.append(line)
            continue
        s, a, t = line.split('|', 2)
        rows.append((int(s), int(a), t))
    return rows, header


xml_path = os.path.join(src, 'ar.xml')
raw = open(xml_path, encoding='utf-8').read()
ar_head = [l for l in re.search(r'<!--(.*?)-->', raw, re.S).group(1).split('\n') if l.startswith('#')]
ar, besmele = [], []
for su in ET.parse(xml_path).getroot().iter('sura'):
    for ay in su.iter('aya'):
        ar.append((int(su.get('index')), int(ay.get('index')), ay.get('text')))
        if ay.get('bismillah'):
            besmele.append((int(su.get('index')), 0, ay.get('bismillah')))
tl, tl_head = tanzil(os.path.join(src, 'tl.txt'))
assert len(ar) == len(tl) == 6236
assert [(s, a) for s, a, _ in ar] == [(s, a) for s, a, _ in tl]
assert ar_head and 'CHANGING IT IS NOT ALLOWED' in '\n'.join(ar_head)

meal, notes = [], []
for i in range(1, 115):
    for r in json.load(open(os.path.join(src, 'rw', '%d.json' % i), encoding='utf-8'))['result']:
        meal.append((int(r['sura']), int(r['aya']), r['translation']))
        if r.get('footnotes'):
            notes.append((int(r['sura']), int(r['aya']), r['footnotes']))
assert [(s, a) for s, a, _ in meal] == [(s, a) for s, a, _ in ar]

ch = json.load(open(os.path.join(src, 'chapters_tr.json'), encoding='utf-8'))['chapters']
assert len(ch) == 114


def esc(t):
    # Satır sonları dosya biçimi için \n olarak saklanır; uygulama geri çevirir. Metin değişmez.
    return t.replace('\\', '\\\\').replace('\r', '').replace('\n', '\\n')


def write(name, header, rows):
    with open(os.path.join(out, name), 'w', encoding='utf-8') as f:
        for h in header:
            f.write(h + '\n')
        for s, a, t in rows:
            f.write('%d|%d|%s\n' % (s, a, esc(t)))


write('arapca.txt', ar_head, ar)
write('besmele.txt', ar_head, besmele)  # biçim: sure|0|besmele
write('okunus.txt', tl_head, tl)
mh = ['# QuranEnc.com - Turkish Translation - Rowwad Translation Center (turkish_rwwad), version 1.0.4',
      '# https://quranenc.com/en/browse/turkish_rwwad',
      '# Metin değiştirilmeden kullanılmıştır.']
write('meal.txt', mh, meal)
write('dipnot.txt', mh, notes)
with open(os.path.join(out, 'sureler.txt'), 'w', encoding='utf-8') as f:
    f.write('# no|türkçe ad|arapça ad|ayet sayısı|iniş yeri (makkah/madinah)\n')
    for c in ch:
        f.write('%d|%s|%s|%d|%s\n' % (c['id'], c['translated_name']['name'], c['name_arabic'],
                                     c['verses_count'], c['revelation_place']))
assert sum(c['verses_count'] for c in ch) == 6236
print('tamam:', out)
