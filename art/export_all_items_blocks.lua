-- aseprite -b art/all_items_blocks.ase --script art/export_all_items_blocks.lua
-- Optional: insert --script-param hue=30 before --script to rotate the palette.
local fs = app.fs
local pixel = app.pixelColor
local sprite = assert(app.sprite, "Open all_items_blocks.ase first")
assert(fs.isFile(sprite.filename), "Save the sprite before exporting")
assert(sprite.colorMode == ColorMode.RGB, "Expected an RGB sprite")

local palette = sprite.palettes[1]
assert(palette and #palette >= 5, "Expected at least five palette colors")
local degrees = tonumber(app.params.hue or "0")
assert(degrees and math.abs(degrees) < math.huge, "hue must be a finite number of degrees")
degrees = degrees % 360

-- Port of Chroma.Color.shiftHue: rotate HSV hue, preserving saturation and value.
local function shiftHue(color)
    local r, g, b = color.red, color.green, color.blue
    local value = math.max(r, g, b)
    local chroma = value - math.min(r, g, b)
    if chroma == 0 or degrees == 0 then
        return r, g, b
    end

    local sector
    if value == r then
        sector = (g - b) / chroma
    elseif value == g then
        sector = 2 + (b - r) / chroma
    else
        sector = 4 + (r - g) / chroma
    end
    local h = ((sector * 60 + degrees) % 360) / 60
    local minimum = value - chroma
    local middle = minimum + math.floor(chroma * (1 - math.abs(h % 2 - 1)) + 0.5)
    local channels = {
        {value, middle, minimum}, {middle, value, minimum},
        {minimum, value, middle}, {minimum, middle, value},
        {middle, minimum, value}, {value, minimum, middle},
    }
    return table.unpack(channels[math.floor(h) + 1])
end

local colors = {}
for index = 0, 4 do
    local name = string.format("%02d", index)
    colors[name] = {shiftHue(palette:getColor(index))}
end

local function tint(source, color)
    local image = source:clone()
    local r, g, b = table.unpack(color)
    for it in image:pixels() do
        local original = it()
        local coverage = pixel.rgbaA(original)
        if coverage > 0 then
            local value = math.max(pixel.rgbaR(original), pixel.rgbaG(original), pixel.rgbaB(original)) / 255
            -- Uniform RGB scaling multiplies HSV value while keeping hue and saturation.
            it(pixel.rgba(
                math.floor(r * value + 0.5),
                math.floor(g * value + 0.5),
                math.floor(b * value + 0.5),
                coverage))
        end
    end
    return image
end

local output = fs.joinPath(fs.filePath(sprite.filename), "output")
fs.makeAllDirectories(output)
assert(fs.isDirectory(output), "Could not create " .. output)

local digits = math.max(2, #tostring(#sprite.frames))
local filenameFormat = "frame_%0" .. digits .. "d.png"
for _, frame in ipairs(sprite.frames) do
    local image = Image(sprite.spec)
    for _, layer in ipairs(sprite.layers) do
        local cel = layer:cel(frame.frameNumber)
        if cel and layer.isVisible then
            local color = colors[layer.name]
            local source = color and tint(cel.image, color) or cel.image
            local opacity = math.floor(cel.opacity * layer.opacity / 255 + 0.5)
            image:drawImage(source, cel.position, opacity, layer.blendMode)
        end
    end

    local filename = string.format(filenameFormat, frame.frameNumber)
    local path = fs.joinPath(output, filename)
    image:saveAs(path)
    assert(fs.isFile(path), "Failed to save " .. path)
end
print(string.format("Exported %d frames to %s", #sprite.frames, output))
