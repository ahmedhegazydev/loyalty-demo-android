import AppKit
// caption.swift <text file> <out.png>: white Arabic text on a dark rounded box, 720 px wide
let args = CommandLine.arguments
let text = try! String(contentsOfFile: args[1], encoding: .utf8).trimmingCharacters(in: .whitespacesAndNewlines)
let width: CGFloat = 720, padding: CGFloat = 26
let para = NSMutableParagraphStyle()
para.alignment = .right
para.baseWritingDirection = .rightToLeft
para.lineSpacing = 6
let font = NSFont(name: "Geeza Pro Bold", size: 30) ?? NSFont.boldSystemFont(ofSize: 30)
let attrs: [NSAttributedString.Key: Any] = [.font: font, .foregroundColor: NSColor.white, .paragraphStyle: para]
let str = NSAttributedString(string: text, attributes: attrs)
let box = str.boundingRect(with: NSSize(width: width - 2 * padding - 20, height: 2000), options: [.usesLineFragmentOrigin, .usesFontLeading])
let height = ceil(box.height) + 2 * padding
let rep = NSBitmapImageRep(bitmapDataPlanes: nil, pixelsWide: Int(width), pixelsHigh: Int(height), bitsPerSample: 8, samplesPerPixel: 4, hasAlpha: true, isPlanar: false, colorSpaceName: .deviceRGB, bytesPerRow: 0, bitsPerPixel: 0)!
NSGraphicsContext.saveGraphicsState()
NSGraphicsContext.current = NSGraphicsContext(bitmapImageRep: rep)
NSColor(calibratedRed: 0.06, green: 0.09, blue: 0.16, alpha: 0.88).setFill()
NSBezierPath(roundedRect: NSRect(x: 10, y: 0, width: width - 20, height: height), xRadius: 22, yRadius: 22).fill()
str.draw(with: NSRect(x: padding + 10, y: padding, width: width - 2 * padding - 20, height: ceil(box.height)), options: [.usesLineFragmentOrigin, .usesFontLeading])
NSGraphicsContext.restoreGraphicsState()
try! rep.representation(using: .png, properties: [:])!.write(to: URL(fileURLWithPath: args[2]))
